package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ClaimStatus
import com.example.model.VerdictLevel
import com.example.ui.HistoryAnalytics
import com.example.ui.theme.VerdictFake
import com.example.ui.theme.VerdictFakeBg
import com.example.ui.theme.VerdictFakeDark
import com.example.ui.theme.VerdictManipulation
import com.example.ui.theme.VerdictManipulationBg
import com.example.ui.theme.VerdictManipulationDark
import com.example.ui.theme.VerdictQuestionable
import com.example.ui.theme.VerdictQuestionableBg
import com.example.ui.theme.VerdictQuestionableDark
import com.example.ui.theme.VerdictReliable
import com.example.ui.theme.VerdictReliableBg
import com.example.ui.theme.VerdictReliableDark

data class VerdictVisuals(
    val color: Color,
    val containerColor: Color,
    val icon: ImageVector
)

@Composable
fun verdictVisuals(verdict: VerdictLevel): VerdictVisuals {
    val isDark = isSystemInDarkTheme()
    return when (verdict) {
        VerdictLevel.RELIABLE -> VerdictVisuals(
            color = if (isDark) VerdictReliableDark else VerdictReliable,
            containerColor = if (isDark) Color(0xFF064E3B) else VerdictReliableBg,
            icon = Icons.Filled.CheckCircle
        )
        VerdictLevel.QUESTIONABLE -> VerdictVisuals(
            color = if (isDark) VerdictQuestionableDark else VerdictQuestionable,
            containerColor = if (isDark) Color(0xFF78350F) else VerdictQuestionableBg,
            icon = Icons.Filled.Help
        )
        VerdictLevel.MANIPULATION -> VerdictVisuals(
            color = if (isDark) VerdictManipulationDark else VerdictManipulation,
            containerColor = if (isDark) Color(0xFF7C2D12) else VerdictManipulationBg,
            icon = Icons.Filled.Warning
        )
        VerdictLevel.FAKE -> VerdictVisuals(
            color = if (isDark) VerdictFakeDark else VerdictFake,
            containerColor = if (isDark) Color(0xFF7F1D1D) else VerdictFakeBg,
            icon = Icons.Filled.Dangerous
        )
    }
}

@Composable
fun claimStatusColor(status: ClaimStatus): Color {
    val isDark = isSystemInDarkTheme()
    return when (status) {
        ClaimStatus.VERIFIED -> if (isDark) VerdictReliableDark else VerdictReliable
        ClaimStatus.DISPUTED -> if (isDark) VerdictQuestionableDark else VerdictQuestionable
        ClaimStatus.REFUTED -> if (isDark) VerdictFakeDark else VerdictFake
    }
}

@Composable
fun FirebaseAiNoticeBanner(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = stringResource(R.string.ai_firebase_notice_title),
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.ai_firebase_notice_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = stringResource(R.string.ai_firebase_notice_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun VerdictBadge(
    verdict: VerdictLevel,
    modifier: Modifier = Modifier
) {
    val visuals = verdictVisuals(verdict)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = visuals.containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = visuals.icon,
                contentDescription = null,
                tint = visuals.color,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = verdict.labelRu,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = visuals.color
            )
        }
    }
}

@Composable
fun CredibilityGauge(
    score: Int,
    verdict: VerdictLevel,
    size: Dp = 116.dp,
    modifier: Modifier = Modifier
) {
    val visuals = verdictVisuals(verdict)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val animatedFraction by animateFloatAsState(
        targetValue = (score.coerceIn(0, 100)) / 100f,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "credibilityGauge"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidth = 11.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            drawArc(
                color = visuals.color,
                startAngle = 140f,
                sweepAngle = 260f * animatedFraction,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score%",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "доверие",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun HistoryBreakdownBar(
    analytics: HistoryAnalytics,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val reliableCol = if (isDark) VerdictReliableDark else VerdictReliable
    val questionableCol = if (isDark) VerdictQuestionableDark else VerdictQuestionable
    val manipulationCol = if (isDark) VerdictManipulationDark else VerdictManipulation
    val fakeCol = if (isDark) VerdictFakeDark else VerdictFake
    val emptyCol = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
        ) {
            val total = analytics.totalCount.coerceAtLeast(1).toFloat()
            if (analytics.totalCount == 0) {
                drawRoundRect(
                    color = emptyCol,
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    size = size
                )
            } else {
                val segments = listOf(
                    analytics.reliableCount to reliableCol,
                    analytics.questionableCount to questionableCol,
                    analytics.manipulationCount to manipulationCol,
                    analytics.fakeCount to fakeCol
                ).filter { it.first > 0 }

                var startX = 0f
                segments.forEachIndexed { index, (count, color) ->
                    val segWidth = (count / total) * size.width
                    val adjustedWidth = if (index == segments.lastIndex) {
                        size.width - startX
                    } else {
                        segWidth
                    }
                    drawRect(
                        color = color,
                        topLeft = Offset(startX, 0f),
                        size = Size(adjustedWidth, size.height)
                    )
                    startX += adjustedWidth
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LegendDot("Достоверно", analytics.reliableCount, reliableCol)
            LegendDot("Спорно", analytics.questionableCount, questionableCol)
            LegendDot("Манипул.", analytics.manipulationCount, manipulationCol)
            LegendDot("Фейк", analytics.fakeCount, fakeCol)
        }
    }
}

@Composable
private fun LegendDot(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color = color, shape = RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "$label: $count",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
