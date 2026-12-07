package com.example.model

enum class VerdictLevel(val labelRu: String, val shortRu: String) {
    RELIABLE("Достоверно", "Надёжно"),
    QUESTIONABLE("Сомнительно", "Нужна проверка"),
    MANIPULATION("Манипуляция", "Искажение фактов"),
    FAKE("Фейк", "Недостоверно")
}

enum class ClaimStatus(val labelRu: String) {
    VERIFIED("Подтверждено"),
    DISPUTED("Требует проверки"),
    REFUTED("Опровергнуто")
}

data class ClaimAssessment(
    val claim: String,
    val status: ClaimStatus,
    val explanation: String
)

data class ManipulationMarker(
    val technique: String,
    val severity: String,
    val detail: String
)

data class NewsAnalysisInput(
    val headline: String,
    val content: String,
    val source: String,
    val imageUri: String? = null
)

data class FactCheckReport(
    val id: Long = 0L,
    val headline: String,
    val contentPreview: String,
    val fullContent: String,
    val source: String,
    val imageUri: String? = null,
    val verdict: VerdictLevel,
    val credibilityScore: Int,
    val sensationalismScore: Int,
    val sourceReliability: String,
    val summary: String,
    val manipulationMarkers: List<ManipulationMarker>,
    val claims: List<ClaimAssessment>,
    val verificationSteps: List<String>,
    val isDemoPlaceholder: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class FollowUpMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isDemoPlaceholder: Boolean = false
)

data class SampleNewsPreset(
    val id: String,
    val tag: String,
    val headline: String,
    val content: String,
    val source: String
)

object SamplePresets {
    val items = listOf(
        SampleNewsPreset(
            id = "fake_urgent",
            tag = "Вброс / Срочно",
            headline = "СРОЧНО! С понедельника все переводы между картами обложат налогом 25% — власти скрывают приказ!",
            content = "Анонимный источник в банковской сфере сообщил, что с нового месяца каждый перевод физлицам автоматически облагается сбором 25%. Официальные СМИ молчат, чтобы не вызвать панику. Немедленно перешлите это сообщение всем знакомым и снимите наличные до выходных!",
            source = "t.me/insiders_shock_24"
        ),
        SampleNewsPreset(
            id = "manipulation_clickbait",
            tag = "Манипуляция",
            headline = "Учёные доказали: популярный утренний напиток за год разрушает иммунитет на 80%",
            content = "Шокирующее исследование зарубежных специалистов показало резкое снижение защитных функций организма у людей, употребляющих кофе ежедневно. Эксперты бьют тревогу и советуют срочно перейти на дорогостоящий травяной комплекс по ссылке в описании.",
            source = "health-secrets-daily.ru"
        ),
        SampleNewsPreset(
            id = "reliable_science",
            tag = "Научный отчёт",
            headline = "Исследователи опубликовали данные наблюдений за солнечной активностью за 2025 год",
            content = "В рецензируемом астрофизическом журнале представлены результаты годового мониторинга солнечных вспышек с трёх наземных обсерваторий и орбитального спутника. Авторы отмечают рост числа средних вспышек на 14% по сравнению с предыдущим циклом и публикуют открытый массив данных для независимой проверки.",
            source = "science-observatory.org/report-2025"
        )
    )
}
