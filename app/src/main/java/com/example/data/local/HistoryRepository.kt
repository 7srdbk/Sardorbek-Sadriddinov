package com.example.data.local

import com.example.model.FactCheckReport
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepository(private val dao: VerificationDao) {
    val reports: Flow<List<FactCheckReport>> = dao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    fun observeReport(id: Long): Flow<FactCheckReport?> = dao.observeById(id).map { entity ->
        entity?.toDomain()
    }

    suspend fun saveReport(report: FactCheckReport): Long {
        return dao.insert(report.toEntity())
    }

    suspend fun deleteReport(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearHistory() {
        dao.clearAll()
    }
}
