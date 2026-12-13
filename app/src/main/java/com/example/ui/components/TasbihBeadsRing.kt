package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TasbihBeadsRing(
    count: Int,
    target: Int,
    tapTrigger: Int,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeTarget = target.coerceAtLeast(1)
    val rawProgress = (count.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tasbih_progress"
    )

    val pressScale = remember { Animatable(1f) }
    val rippleAlpha = remember { Animatable(0f) }

    LaunchedEffect(tapTrigger) {
        if (tapTrigger > 0) {
            pressScale.snapTo(0.95f)
            rippleAlpha.snapTo(0.45f)
            pressScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium)
            )
            rippleAlpha.animateTo(0f, animationSpec = tween(320))
        }
    }

    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val gold = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    Box(
        modifier = modifier
            .sizeIn(maxWidth = 310.dp, maxHeight = 310.dp)
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        // Outer progress ring & 33 decorative tasbih bead markers
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val inset = 22.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            // Subtle tap glow pulse
            if (rippleAlpha.value > 0.01f) {
                drawCircle(
                    color = gold.copy(alpha = rippleAlpha.value * 0.4f),
                    radius = size.minDimension / 2f
                )
            }

            // Track ring
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Active progress arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(gold, primary, gold)
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // 33 Subtle outer bead markers around the ring
            val beadCount = 33
            val beadRingRadius = size.minDimension / 2f - 6.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)
            val activeBeads = ((count % beadCount)).let { if (count > 0 && it == 0) beadCount else it }
            for (i in 0 until beadCount) {
                val angleRad = Math.toRadians((-90.0 + i * (360.0 / beadCount)))
                val bx = center.x + (beadRingRadius * cos(angleRad)).toFloat()
                val by = center.y + (beadRingRadius * sin(angleRad)).toFloat()
                val isLit = i < activeBeads
                drawCircle(
                    color = if (isLit) gold else trackColor.copy(alpha = 0.7f),
                    radius = if (isLit) 3.4.dp.toPx() else 2.2.dp.toPx(),
                    center = Offset(bx, by)
                )
            }
        }

        // Tactile 3D-feel center press circle
        val interactionSource = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .fillMaxSize(0.70f)
                .scale(pressScale.value)
                .shadow(
                    elevation = 14.dp,
                    shape = CircleShape,
                    ambientColor = primary.copy(alpha = 0.45f),
                    spotColor = primary.copy(alpha = 0.55f)
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.88f),
                            primary,
                            primaryContainer.copy(alpha = 0.95f)
                        ),
                        center = Offset(120f, 100f),
                        radius = 450f
                    )
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = gold),
                    role = Role.Button,
                    onClick = onTap
                )
                .testTag("tasbih_tap_circle")
                .semantics {
                    contentDescription = "زر التسبيح، العدد الحالي $count من $safeTarget"
                },
            contentAlignment = Alignment.Center
        ) {
            // Subtle inner gold rim
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                drawCircle(
                    color = gold.copy(alpha = 0.45f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "من $safeTarget",
                    style = MaterialTheme.typography.labelLarge,
                    color = onPrimary.copy(alpha = 0.85f)
                )
            }
        }
    }
}
