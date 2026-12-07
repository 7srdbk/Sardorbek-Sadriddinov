package com.example.data.ai

import com.example.model.FactCheckReport
import com.example.model.NewsAnalysisInput

interface AiFactCheckRepository {
    val isPlaceholderMode: Boolean

    suspend fun analyzeNews(input: NewsAnalysisInput): FactCheckReport

    suspend fun askFollowUp(report: FactCheckReport, question: String): String
}
