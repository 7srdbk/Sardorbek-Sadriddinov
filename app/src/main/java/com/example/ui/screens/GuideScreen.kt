package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.FirebaseAiNoticeBanner

private data class MethodologyItem(
    val title: String,
    val summary: String,
    val tips: List<String>,
    val icon: ImageVector
)

private val methodologyItems = listOf(
    MethodologyItem(
        title = "Проверка первоисточника",
        summary = "Фейки часто маскируются под инсайды без имени автора, даты или проверяемого документа.",
        tips = listOf(
            "Ищите ссылку на исходный документ, реестр или пресс-релиз.",
            "Проверьте домен сайта: мошенники нередко используют похожие адреса-клоны."
        ),
        icon = Icons.Filled.Public
    ),
    MethodologyItem(
        title = "Эмоциональный прессинг и кликбейт",
        summary = "Призывы «срочно перешлите», слова «шок», «власти скрывают» — главный маркер манипуляции.",
        tips = listOf(
            "Отделите эмоциональную оценку от проверяемых фактов (кто, где, когда).",
            "Сравните кричащий заголовок с содержанием самого текста."
        ),
        icon = Icons.Filled.Psychology
    ),
    MethodologyItem(
        title = "Манипуляция статистикой",
        summary = "Проценты и графики без указания выборки, периода и методики искажают реальную картину.",
        tips = listOf(
            "Уточните абсолютные числа за громкими процентами.",
            "Обратите внимание на обрезанную шкалу или смешение корреляции с причиной."
        ),
        icon = Icons.Filled.QueryStats
    ),
    MethodologyItem(
        title = "Подделка фото и скриншотов",
        summary = "Старые снимки и отредактированные скриншоты мессенджеров выдают за свежие новости.",
        tips = listOf(
            "Используйте обратный поиск по изображению для поиска первой публикации.",
            "Проверяйте шрифты, отступы и погодные/временные детали на кадре."
        ),
        icon = Icons.Filled.ImageSearch
    )
)

private val quickChecklist = listOf(
    "Указан конкретный первоисточник или документ",
    "Новость подтверждена минимум в 2 независимых СМИ",
    "В тексте есть точная дата и место события",
    "Заголовок не давит на страх или панику"
)

@Composable
fun GuideScreen(
    isPlaceholderMode: Boolean,
    modifier: Modifier = Modifier
) {
    var expandedIndex by remember { mutableIntStateOf(0) }
    val checklistState = remember { mutableStateMapOf<Int, Boolean>() }
    val checkedCount = quickChecklist.indices.count { checklistState[it] == true }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.guide_title),
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                text = stringResource(R.string.guide_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isPlaceholderMode) {
                FirebaseAiNoticeBanner()
            }

            // Interactive 10-second self-check card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FactCheck,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Экспресс-тест новости",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = "$checkedCount/${quickChecklist.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { checkedCount / quickChecklist.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    )
                    quickChecklist.forEachIndexed { idx, label ->
                        val checked = checklistState[idx] == true
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { checklistState[idx] = !checked }
                                .testTag("guide_check_$idx"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { checklistState[idx] = it }
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    Text(
                        text = when (checkedCount) {
                            4 -> "Отлично: материал соответствует базовым стандартам достоверности."
                            in 2..3 -> "Осторожно: проверьте недостающие пункты перед распространением."
                            else -> "Высокий риск: без подтверждения источников доверять материалу нельзя."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Expandable methodology cards
            methodologyItems.forEachIndexed { index, item ->
                val isExpanded = expandedIndex == index
                Card(
                    onClick = { expandedIndex = if (isExpanded) -1 else index },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guide_card_$index"),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (isExpanded) "Свернуть" else "Развернуть"
                            )
                        }
                        Text(
                            text = item.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                item.tips.forEach { tip ->
                                    Text(
                                        text = "• $tip",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
