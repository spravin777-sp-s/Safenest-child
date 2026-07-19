package com.safenest.child.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safenest.child.ui.theme.DangerRed
import com.safenest.child.ui.theme.Surface3
import com.safenest.child.ui.theme.SuccessGreen
import com.safenest.child.ui.theme.TextPrimary
import com.safenest.child.ui.theme.TextSecondary
import com.safenest.child.ui.theme.WarningAmber

@Composable
fun WellnessGauge(
    score: Int,
    modifier: Modifier = Modifier
) {
    val clampedScore = score.coerceIn(0, 100)

    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(clampedScore) {
        animatedProgress.animateTo(
            targetValue = clampedScore / 100f,
            animationSpec = tween(durationMillis = 1200)
        )
    }

    val gaugeColor = when {
        clampedScore < 40 -> DangerRed
        clampedScore <= 70 -> WarningAmber
        else -> SuccessGreen
    }

    val label = when {
        clampedScore >= 85 -> "Excellent"
        clampedScore >= 70 -> "Good"
        clampedScore >= 40 -> "Fair"
        else -> "Needs Attention"
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 16.dp.toPx()
                val padding = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.width - strokeWidth)
                val topLeft = Offset(padding, padding)

                // Background track
                drawArc(
                    color = Surface3,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Filled arc
                val sweepAngle = 180f * animatedProgress.value
                if (sweepAngle > 0f) {
                    drawArc(
                        color = gaugeColor,
                        startAngle = 180f,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${(animatedProgress.value * 100).toInt()}",
                    color = TextPrimary,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "/ 100",
                    color = MaterialTheme.colorScheme.outline,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            color = gaugeColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}
