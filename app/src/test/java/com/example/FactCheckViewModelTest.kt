package com.example

import com.example.data.ai.PlaceholderAiFactCheckRepository
import com.example.data.local.HistoryRepository
import com.example.data.local.VerificationDao
import com.example.data.local.VerificationEntity
import com.example.model.NewsAnalysisInput
import com.example.model.SamplePresets
import com.example.model.VerdictLevel
import com.example.ui.AnalysisUiState
import com.example.ui.FactCheckViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class InMemoryVerificationDao : VerificationDao {
    private val items = MutableStateFlow<List<VerificationEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<VerificationEntity>> = items

    override fun observeById(id: Long): Flow<VerificationEntity?> = items.map { list ->
        list.firstOrNull { it.id == id }
    }

    override suspend fun insert(entity: VerificationEntity): Long {
        val assignedId = if (entity.id == 0L) nextId++ else entity.id
        val saved = entity.copy(id = assignedId)
        items.value = listOf(saved) + items.value.filterNot { it.id == assignedId }
        return assignedId
    }

    override suspend fun deleteById(id: Long) {
        items.value = items.value.filterNot { it.id == id }
    }

    override suspend fun clearAll() {
        items.value = emptyList()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class FactCheckViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var historyRepository: HistoryRepository
    private lateinit var aiRepository: PlaceholderAiFactCheckRepository
    private lateinit var viewModel: FactCheckViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        historyRepository = HistoryRepository(InMemoryVerificationDao())
        aiRepository = PlaceholderAiFactCheckRepository()
        viewModel = FactCheckViewModel(aiRepository, historyRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `placeholder repository detects fake signals and labels demo output`() = runTest {
        val fakePreset = SamplePresets.items.first { it.id == "fake_urgent" }
        val report = aiRepository.analyzeNews(
            NewsAnalysisInput(
                headline = fakePreset.headline,
                content = fakePreset.content,
                source = fakePreset.source
            )
        )
        assertEquals(VerdictLevel.FAKE, report.verdict)
        assertTrue(report.isDemoPlaceholder)
        assertTrue(report.summary.contains("Демо-шаблон"))
        assertTrue(report.credibilityScore < 30)
    }

    @Test
    fun `placeholder repository detects reliable sample and labels followUp`() = runTest {
        val reliablePreset = SamplePresets.items.first { it.id == "reliable_science" }
        val report = aiRepository.analyzeNews(
            NewsAnalysisInput(
                headline = reliablePreset.headline,
                content = reliablePreset.content,
                source = reliablePreset.source
            )
        )
        assertEquals(VerdictLevel.RELIABLE, report.verdict)
        assertTrue(report.credibilityScore >= 80)

        val followUp = aiRepository.askFollowUp(report, "Почему такая оценка?")
        assertTrue(followUp.contains("Демо-ответ ИИ"))
    }

    @Test
    fun `viewModel rejects empty input and persists analyzed sample to repository`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val vm = FactCheckViewModel(aiRepository, historyRepository)

        vm.analyzeCurrentInput("Empty error")
        assertTrue(vm.analysisState.value is AnalysisUiState.Error)

        vm.applySamplePreset(SamplePresets.items.first())
        vm.analyzeCurrentInput("Empty error")
        advanceUntilIdle()

        val saved = historyRepository.reports.first()
        assertEquals(1, saved.size)
        assertEquals(VerdictLevel.FAKE, saved.first().verdict)
    }
}
