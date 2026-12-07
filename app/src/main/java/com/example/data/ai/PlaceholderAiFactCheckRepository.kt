package com.example.data.ai

import com.example.model.ClaimAssessment
import com.example.model.ClaimStatus
import com.example.model.FactCheckReport
import com.example.model.ManipulationMarker
import com.example.model.NewsAnalysisInput
import com.example.model.VerdictLevel
import kotlinx.coroutines.delay

/**
 * Placeholder implementation used when Firebase setup is declined.
 * Returns clearly labeled sample responses without calling external APIs or embedding API keys.
 */
class PlaceholderAiFactCheckRepository : AiFactCheckRepository {
    override val isPlaceholderMode: Boolean = true

    override suspend fun analyzeNews(input: NewsAnalysisInput): FactCheckReport {
        delay(850L)

        val combinedText = buildString {
            append(input.headline)
            append(' ')
            append(input.content)
            append(' ')
            append(input.source)
        }.lowercase()

        val hasImage = !input.imageUri.isNullOrBlank()
        val displayHeadline = input.headline.trim().ifBlank {
            input.content.trim().lineSequence().firstOrNull()?.take(90)
                ?: if (hasImage) "Анализ прикреплённого скриншота" else "Проверка материала"
        }
        val cleanContent = input.content.trim().ifBlank {
            if (hasImage) "Изображение или скриншот публикации (${input.source.ifBlank { "источник не указан" }})"
            else input.headline.trim()
        }
        val cleanSource = input.source.trim().ifBlank { "Источник не указан" }

        val fakeSignals = listOf(
            "срочно", "скрывают", "власти молчат", "перешлите", "разошлите",
            "тайный", "чипир", "шок", "100%", "все карты", "налогом 25",
            "снимите наличные", "вброс", "немедленно", "анонимный источник"
        )
        val manipulationSignals = listOf(
            "шокирующ", "бьют тревогу", "учёные доказали", "ученые доказали",
            "разрушает", "сенсац", "по ссылке в описании", "секрет",
            "невероятно", "тайна", "скандал", "чудо-средство", "clickbait"
        )
        val reliableSignals = listOf(
            "исследован", "обсерватори", "рецензируем", "опубликован",
            "статистик", "министерств", "отчёт", "отчет", "массив данных",
            "университет", "независимой проверки", "официальн"
        )

        val fakeHits = fakeSignals.count { it in combinedText }
        val manipulationHits = manipulationSignals.count { it in combinedText }
        val reliableHits = reliableSignals.count { it in combinedText }

        return when {
            fakeHits >= 2 || (fakeHits >= 1 && manipulationHits >= 1) -> {
                buildFakeSampleReport(displayHeadline, cleanContent, cleanSource, input.imageUri, hasImage)
            }
            manipulationHits >= 1 -> {
                buildManipulationSampleReport(displayHeadline, cleanContent, cleanSource, input.imageUri, hasImage)
            }
            reliableHits >= 2 -> {
                buildReliableSampleReport(displayHeadline, cleanContent, cleanSource, input.imageUri, hasImage)
            }
            else -> {
                buildQuestionableSampleReport(displayHeadline, cleanContent, cleanSource, input.imageUri, hasImage)
            }
        }
    }

    override suspend fun askFollowUp(report: FactCheckReport, question: String): String {
        delay(550L)
        val q = question.lowercase()
        val detail = when {
            "источник" in q || "сайт" in q || "канал" in q ->
                "В демонстрационном примере источник «${report.source}» оценивается как требующий перекрёстной проверки: ищите первоисточник документа, дату регистрации домена и подтверждения в независимых реестрах."
            "манипул" in q || "почему" in q || "признак" in q ->
                "Ключевыми факторами для демонстрационного вердикта «${report.verdict.labelRu}» стали индекс сенсационности (${report.sensationalismScore}%) и наличие характерных речевых маркеров давления или отсутствия верифицируемых ссылок."
            "скрин" in q || "фото" in q || "изображ" in q ->
                "При проверке изображений рекомендуется выполнить обратный поиск по картинке, проверить метаданные, шрифты интерфейса и сопоставить дату события."
            else ->
                "Для материала «${report.headline.take(60)}» (индекс доверия ${report.credibilityScore}/100) рекомендуется проверить исходные цитаты, официальные публикации ведомств и наличие альтернативных подтверждений."
        }
        return "[Демо-ответ ИИ — требуется Firebase]\n$detail"
    }

    private fun buildFakeSampleReport(
        headline: String,
        content: String,
        source: String,
        imageUri: String?,
        hasImage: Boolean
    ): FactCheckReport {
        val markers = mutableListOf(
            ManipulationMarker(
                technique = "Искусственная срочность и паника",
                severity = "Высокий риск",
                detail = "Призывы к немедленным действиям и массовой пересылке характерны для вирусных вбросов."
            ),
            ManipulationMarker(
                technique = "Апелляция к анонимным инсайдерам",
                severity = "Высокий риск",
                detail = "Утверждения не подкреплены проверяемым документом, номером постановления или именованным спикером."
            ),
            ManipulationMarker(
                technique = "Теория сокрытия фактов",
                severity = "Средний риск",
                detail = "Формулировка «СМИ молчат / власти скрывают» используется для блокировки критической проверки."
            )
        )
        if (hasImage) {
            markers.add(
                ManipulationMarker(
                    technique = "Неподтверждённый скриншот",
                    severity = "Средний риск",
                    detail = "Скриншоты мессенджеров и лент часто подделываются через редактирование HTML или графические редакторы."
                )
            )
        }
        return FactCheckReport(
            headline = headline,
            contentPreview = content.take(140),
            fullContent = content,
            source = source,
            imageUri = imageUri,
            verdict = VerdictLevel.FAKE,
            credibilityScore = 14,
            sensationalismScore = 92,
            sourceReliability = "Низкая — анонимный или неавторитетный канал",
            summary = "[Демо-шаблон ИИ] Материал содержит классические признаки дезинформации и вирусного вброса: нагнетание срочности, отсутствие верифицируемых первоисточников и призыв к эмоциональной реакции вместо проверки фактов.",
            manipulationMarkers = markers,
            claims = listOf(
                ClaimAssessment(
                    claim = "Утверждение о скрытых массовых ограничениях или сборах без официального анонса",
                    status = ClaimStatus.REFUTED,
                    explanation = "Демо-анализ: значимые регуляторные и финансовые решения требуют официальной публикации нормативных актов в открытых реестрах."
                ),
                ClaimAssessment(
                    claim = "Ссылка на «анонимный источник» как единственное доказательство",
                    status = ClaimStatus.DISPUTED,
                    explanation = "Демо-анализ: отсутствие проверяемого субъекта делает факт невозможным для независимой верификации."
                )
            ),
            verificationSteps = listOf(
                "Проверьте официальные сайты профильных ведомств и реестры правовых актов.",
                "Выполните поиск по ключевым фразам новости в авторитетных информационных агентствах.",
                "Не пересылайте сообщение до появления подтверждения из 2–3 независимых источников."
            ),
            isDemoPlaceholder = true
        )
    }

    private fun buildManipulationSampleReport(
        headline: String,
        content: String,
        source: String,
        imageUri: String?,
        hasImage: Boolean
    ): FactCheckReport {
        val markers = mutableListOf(
            ManipulationMarker(
                technique = "Кликбейт и преувеличение цифр",
                severity = "Высокий риск",
                detail = "Громкие абсолютные показатели («на 80%», «полностью разрушает») без указания выборки и методологии."
            ),
            ManipulationMarker(
                technique = "Скрытая коммерческая нативность",
                severity = "Средний риск",
                detail = "Запугивание читателя используется как подводка к продаже стороннего товара или переходу по ссылке."
            )
        )
        if (hasImage) {
            markers.add(
                ManipulationMarker(
                    technique = "Вырванный из контекста визуал",
                    severity = "Средний риск",
                    detail = "Изображение может относиться к другому событию или быть иллюстративным стоком."
                )
            )
        }
        return FactCheckReport(
            headline = headline,
            contentPreview = content.take(140),
            fullContent = content,
            source = source,
            imageUri = imageUri,
            verdict = VerdictLevel.MANIPULATION,
            credibilityScore = 34,
            sensationalismScore = 81,
            sourceReliability = "Сомнительная — признаки рекламной или кликбейт-подачи",
            summary = "[Демо-шаблон ИИ] Текст опирается на эмоциональные триггеры и искажённую интерпретацию «исследований» без ссылки на рецензируемую публикацию, вероятно с целью привлечения трафика или продвижения продукта.",
            manipulationMarkers = markers,
            claims = listOf(
                ClaimAssessment(
                    claim = "Обобщённая ссылка на «учёных и экспертов» без имён и журналов",
                    status = ClaimStatus.DISPUTED,
                    explanation = "Демо-анализ: в добросовестных научных новостях всегда указываются университет, журнал и год публикации."
                ),
                ClaimAssessment(
                    claim = "Резкий причинно-следственный вывод с преувеличенным процентом",
                    status = ClaimStatus.REFUTED,
                    explanation = "Демо-анализ: корреляция в популярных пересказах часто выдаётся за прямое разрушительное воздействие."
                )
            ),
            verificationSteps = listOf(
                "Найдите оригинальную научную статью по имени исследователей или названию института.",
                "Проверьте, не содержит ли публикация партнёрских ссылок или рекламы «чудо-средств».",
                "Сравните формулировку заголовка с фактическими выводами текста."
            ),
            isDemoPlaceholder = true
        )
    }

    private fun buildReliableSampleReport(
        headline: String,
        content: String,
        source: String,
        imageUri: String?,
        hasImage: Boolean
    ): FactCheckReport {
        val markers = listOf(
            ManipulationMarker(
                technique = "Нейтральный информационный стиль",
                severity = "Низкий риск",
                detail = "Отсутствуют эмоциональные призывы, паническая лексика и скрытые коммерческие вставки."
            ),
            ManipulationMarker(
                technique = "Проверяемая методология",
                severity = "Низкий риск",
                detail = "Упомянуты конкретные источники данных, период наблюдений и возможность независимой сверки."
            )
        )
        return FactCheckReport(
            headline = headline,
            contentPreview = content.take(140),
            fullContent = content,
            source = source,
            imageUri = imageUri,
            verdict = VerdictLevel.RELIABLE,
            credibilityScore = 88,
            sensationalismScore = 16,
            sourceReliability = "Высокая — академический или официальный формат изложения",
            summary = "[Демо-шаблон ИИ] Материал изложен в сбалансированном фактологическом стиле, содержит проверяемые параметры, ссылки на данные наблюдений и не демонстрирует явных манипулятивных приёмов.",
            manipulationMarkers = markers,
            claims = listOf(
                ClaimAssessment(
                    claim = "Публикация данных в рецензируемом профильном издании",
                    status = ClaimStatus.VERIFIED,
                    explanation = "Демо-анализ: наличие нескольких независимых наблюдательных баз и открытых данных повышает достоверность."
                ),
                ClaimAssessment(
                    claim = "Количественная оценка изменения показателя по сравнению с прошлым периодом",
                    status = ClaimStatus.VERIFIED,
                    explanation = "Демо-анализ: сформулирована конкретная база сравнения без кликбейтных преувеличений."
                )
            ),
            verificationSteps = listOf(
                if (hasImage) "Сверьте график или иллюстрацию на скриншоте с первоисточником отчёта." else "Откройте исходную публикацию в журнале по DOI или названию отчёта.",
                "Убедитесь, что приведённые цифры не устарели для текущей даты."
            ),
            isDemoPlaceholder = true
        )
    }

    private fun buildQuestionableSampleReport(
        headline: String,
        content: String,
        source: String,
        imageUri: String?,
        hasImage: Boolean
    ): FactCheckReport {
        val markers = mutableListOf(
            ManipulationMarker(
                technique = "Недостаток контекста и ссылок",
                severity = "Средний риск",
                detail = "Фрагмент слишком краткий или не содержит прямых ссылок на первоисточники для окончательного вывода."
            )
        )
        if (hasImage) {
            markers.add(
                ManipulationMarker(
                    technique = "Требуется визуальная атрибуция",
                    severity = "Средний риск",
                    detail = "Скриншот или фото необходимо проверить через обратный поиск изображений на дату первой публикации."
                )
            )
        }
        return FactCheckReport(
            headline = headline,
            contentPreview = content.take(140),
            fullContent = content,
            source = source,
            imageUri = imageUri,
            verdict = VerdictLevel.QUESTIONABLE,
            credibilityScore = 54,
            sensationalismScore = 42,
            sourceReliability = "Неопределённая — требуется дополнительная проверка",
            summary = "[Демо-шаблон ИИ] В представленном фрагменте недостаточно проверяемых фактов, дат или официальных ссылок для однозначного подтверждения либо опровержения. Требуется сопоставление с первоисточниками.",
            manipulationMarkers = markers,
            claims = listOf(
                ClaimAssessment(
                    claim = headline,
                    status = ClaimStatus.DISPUTED,
                    explanation = "Демо-анализ: утверждение требует проверки через независимые новостные ленты и первичные документы."
                )
            ),
            verificationSteps = listOf(
                "Проверьте дату и автора первоначальной публикации.",
                "Найдите минимум два независимых подтверждения в профильных медиа.",
                if (hasImage) "Выполните обратный поиск по прикреплённому изображению." else "Запросите полную цитату или ссылку на документ."
            ),
            isDemoPlaceholder = true
        )
    }
}
