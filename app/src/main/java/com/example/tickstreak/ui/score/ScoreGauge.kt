package com.example.tickstreak.ui.score

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.tickstreak.ui.theme.AppColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ScoreGauge(
    scorePercent: Double,
    modifier: Modifier = Modifier,
    height: Dp = 150.dp,
    strokeWidth: Dp = 18.dp,
) {
    val targetFraction = (scorePercent / 100.0).toFloat().coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 650),
        label = "gaugeNeedle",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height),
        ) {
            val strokePx = strokeWidth.toPx()
            val radius = (minOf(size.width / 2f, size.height) - strokePx).coerceAtLeast(10f)
            val centerX = size.width / 2f
            val centerY = size.height - strokePx * 0.7f
            val topLeft = Offset(centerX - radius, centerY - radius)
            val arcSize = Size(radius * 2f, radius * 2f)

            val gap = 16f
            // Left red arc: 180 to 228 deg
            drawArc(
                color = AppColors.ScoreRed,
                startAngle = 180f,
                sweepAngle = 60f - gap * 0.75f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            // Top amber arc: centered around 270 deg
            drawArc(
                color = AppColors.ScoreAmber,
                startAngle = 240f + gap * 0.5f,
                sweepAngle = 60f - gap,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            // Right green arc: 312 to 360 deg
            drawArc(
                color = AppColors.ScoreGreen,
                startAngle = 300f + gap * 0.75f,
                sweepAngle = 60f - gap * 0.75f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            // Needle: 180 deg (left) -> 360 deg (right)
            val angleDeg = 180.0 + 180.0 * animatedFraction.toDouble()
            val angleRad = angleDeg * (PI / 180.0)
            val needleLen = radius - strokePx * 0.85f
            val tipX = centerX + (needleLen * cos(angleRad)).toFloat()
            val tipY = centerY + (needleLen * sin(angleRad)).toFloat()

            drawLine(
                color = Color(0xFFB0B0B6),
                start = Offset(centerX, centerY),
                end = Offset(tipX, tipY),
                strokeWidth = (strokePx * 0.34f).coerceAtLeast(3.dp.toPx()),
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = Color(0xFFD0D0D6),
                radius = (strokePx * 0.45f).coerceAtLeast(5.dp.toPx()),
                center = Offset(centerX, centerY),
            )
        }
    }
}
