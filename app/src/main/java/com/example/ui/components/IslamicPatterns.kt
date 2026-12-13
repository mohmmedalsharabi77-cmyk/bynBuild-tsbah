package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IslamicGeometricBackground(
    modifier: Modifier = Modifier,
    patternAlpha: Float = 0.045f,
    content: @Composable BoxScope.() -> Unit
) {
    val lineColor = MaterialTheme.colorScheme.secondary.copy(alpha = patternAlpha)
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 110.dp.toPx()
            val radius = 26.dp.toPx()
            val cols = (size.width / step).toInt() + 2
            val rows = (size.height / step).toInt() + 2
            for (r in 0..rows) {
                for (c in 0..cols) {
                    val cx = c * step + if (r % 2 == 1) step / 2f else 0f
                    val cy = r * step
                    drawEightPointStar(
                        center = Offset(cx, cy),
                        outerRadius = radius,
                        innerRadius = radius * 0.45f,
                        color = lineColor
                    )
                }
            }
        }
        content()
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawEightPointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path()
    val points = 16
    for (i in 0 until points) {
        val angle = (i * 2.0 * Math.PI / points) - Math.PI / 2.0
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color, style = Stroke(width = 1.2.dp.toPx()))
}

@Composable
fun LuxuryCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 2.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
    borderColor: Color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val border = BorderStroke(1.dp, borderColor)
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = elevation),
            border = border
        ) {
            content()
        }
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = elevation),
            border = border
        ) {
            content()
        }
    }
}

@Composable
fun GoldDivider(modifier: Modifier = Modifier) {
    val gold = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
    Canvas(
        modifier = modifier
            .padding(vertical = 4.dp)
    ) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        drawLine(
            color = gold,
            start = Offset(0f, midY),
            end = Offset(midX - 12.dp.toPx(), midY),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = gold,
            start = Offset(midX + 12.dp.toPx(), midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx()
        )
        drawCircle(
            color = gold,
            radius = 3.5.dp.toPx(),
            center = Offset(midX, midY)
        )
    }
}
