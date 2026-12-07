package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiFactCheckRepository
import com.example.data.local.HistoryRepository
import com.example.model.FactCheckReport
import com.example.model.FollowUpMessage
import com.example.model.NewsAnalysisInput
import com.example.model.SampleNewsPreset
import com.example.model.VerdictLevel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AnalysisUiState {
    data object Idle : AnalysisUiState
    data object Analyzing : AnalysisUiState
    data class Error(val message: String) : AnalysisUiState
}

data class VerifyInputState(
    val headline: String = "",
    val content: String = "",
    val source: String = "",
    val imageUri: String? = null
)

data class HistoryAnalytics(
    val totalCount: Int = 0,
    val averageCredibility: Int = 0,
    val reliableCount: Int = 0,
    val questionableCount: Int = 0,
    val manipulationCount: Int = 0,
    val fakeCount: Int = 0
)

class FactCheckViewModel(
    private val aiRepository: AiFactCheckRepository,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    val isPlaceholderMode: Boolean = aiRepository.isPlaceholderMode

    private val _inputState = MutableStateFlow(VerifyInputState())
    val inputState: StateFlow<VerifyInputState> = _inputState.asStateFlow()

    private val _analysisState = MutableStateFlow<AnalysisUiState>(AnalysisUiState.Idle)
    val analysisState: StateFlow<AnalysisUiState> = _analysisState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow<VerdictLevel?>(null)
    val selectedFilter: StateFlow<VerdictLevel?> = _selectedFilter.asStateFlow()

    private val _openReportEvent = MutableSharedFlow<Long>(extraBufferCapacity = 1)
    val openReportEvent: SharedFlow<Long> = _openReportEvent.asSharedFlow()

    private val _followUpByReport = MutableStateFlow<Map<Long, List<FollowUpMessage>>>(emptyMap())
    val followUpByReport: StateFlow<Map<Long, List<FollowUpMessage>>> = _followUpByReport.asStateFlow()

    private val _isFollowUpLoading = MutableStateFlow(false)
    val isFollowUpLoading: StateFlow<Boolean> = _isFollowUpLoading.asStateFlow()

    val allReports: StateFlow<List<FactCheckReport>> = historyRepository.reports
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val filteredReports: StateFlow<List<FactCheckReport>> = combine(
        allReports,
        _searchQuery,
        _selectedFilter
    ) { reports, query, filter ->
        val trimmed = query.trim().lowercase()
        reports.filter { report ->
            val matchesFilter = filter == null || report.verdict == filter
            val matchesQuery = trimmed.isEmpty() ||
                report.headline.lowercase().contains(trimmed) ||
                report.source.lowercase().contains(trimmed) ||
                report.contentPreview.lowercase().contains(trimmed)
            matchesFilter && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val analytics: StateFlow<HistoryAnalytics> = allReports.map { list ->
        if (list.isEmpty()) {
            HistoryAnalytics()
        } else {
            HistoryAnalytics(
                totalCount = list.size,
                averageCredibility = list.map { it.credibilityScore }.average().toInt(),
                reliableCount = list.count { it.verdict == VerdictLevel.RELIABLE },
                questionableCount = list.count { it.verdict == VerdictLevel.QUESTIONABLE },
                manipulationCount = list.count { it.verdict == VerdictLevel.MANIPULATION },
                fakeCount = list.count { it.verdict == VerdictLevel.FAKE }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = HistoryAnalytics()
    )

    fun observeReport(id: Long): Flow<FactCheckReport?> = historyRepository.observeReport(id)

    fun updateHeadline(value: String) {
        _inputState.update { it.copy(headline = value) }
        clearErrorIfNeeded()
    }

    fun updateContent(value: String) {
        _inputState.update { it.copy(content = value) }
        clearErrorIfNeeded()
    }

    fun updateSource(value: String) {
        _inputState.update { it.copy(source = value) }
        clearErrorIfNeeded()
    }

    fun updateImageUri(uri: String?) {
        _inputState.update { it.copy(imageUri = uri) }
        clearErrorIfNeeded()
    }

    fun applySamplePreset(preset: SampleNewsPreset) {
        _inputState.value = VerifyInputState(
            headline = preset.headline,
            content = preset.content,
            source = preset.source,
            imageUri = null
        )
        _analysisState.value = AnalysisUiState.Idle
    }

    fun clearInputs() {
        _inputState.value = VerifyInputState()
        _analysisState.value = AnalysisUiState.Idle
    }

    private fun clearErrorIfNeeded() {
        if (_analysisState.value is AnalysisUiState.Error) {
            _analysisState.value = AnalysisUiState.Idle
        }
    }

    fun analyzeCurrentInput(emptyErrorMessage: String) {
        val current = _inputState.value
        val hasAnyInput = current.headline.isNotBlank() ||
            current.content.isNotBlank() ||
            current.source.isNotBlank() ||
            !current.imageUri.isNullOrBlank()

        if (!hasAnyInput) {
            _analysisState.value = AnalysisUiState.Error(emptyErrorMessage)
            return
        }

        if (_analysisState.value is AnalysisUiState.Analyzing) return

        viewModelScope.launch {
            _analysisState.value = AnalysisUiState.Analyzing
            try {
                val report = aiRepository.analyzeNews(
                    NewsAnalysisInput(
                        headline = current.headline,
                        content = current.content,
                        source = current.source,
                        imageUri = current.imageUri
                    )
                )
                val insertedId = historyRepository.saveReport(report)
                _analysisState.value = AnalysisUiState.Idle
                _openReportEvent.emit(insertedId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _analysisState.value = AnalysisUiState.Error(
                    e.localizedMessage ?: "Не удалось выполнить анализ материала."
                )
            }
        }
    }

    fun askFollowUp(report: FactCheckReport, question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _isFollowUpLoading.value) return

        val userMsg = FollowUpMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed,
            isDemoPlaceholder = false
        )
        _followUpByReport.update { map ->
            map + (report.id to (map[report.id].orEmpty() + userMsg))
        }

        viewModelScope.launch {
            _isFollowUpLoading.value = true
            try {
                val answer = aiRepository.askFollowUp(report, trimmed)
                val aiMsg = FollowUpMessage(
                    id = "a_${System.currentTimeMillis()}",
                    isUser = false,
                    text = answer,
                    isDemoPlaceholder = aiRepository.isPlaceholderMode
                )
                _followUpByReport.update { map ->
                    map + (report.id to (map[report.id].orEmpty() + aiMsg))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val errMsg = FollowUpMessage(
                    id = "e_${System.currentTimeMillis()}",
                    isUser = false,
                    text = e.localizedMessage ?: "Ошибка получения ответа.",
                    isDemoPlaceholder = false
                )
                _followUpByReport.update { map ->
                    map + (report.id to (map[report.id].orEmpty() + errMsg))
                }
            } finally {
                _isFollowUpLoading.value = false
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFilter(verdict: VerdictLevel?) {
        _selectedFilter.value = if (_selectedFilter.value == verdict) null else verdict
    }

    fun deleteReport(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteReport(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyRepository.clearHistory()
        }
    }

    class Factory(
        private val aiRepository: AiFactCheckRepository,
        private val historyRepository: HistoryRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FactCheckViewModel(aiRepository, historyRepository) as T
        }
    }
}
