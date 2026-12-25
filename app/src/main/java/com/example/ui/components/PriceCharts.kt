package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PricePoint
import com.example.data.formatWholeCurrency
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MonoFontFamily

@Composable
fun PriceHistoryChart(
    points: List<PricePoint>,
    targetPriceCents: Long? = null,
    modifier: Modifier = Modifier
) {
    if (points.size < 2) return
    val minPrice = minOf(
        points.minOf { it.priceCents },
        targetPriceCents ?: Long.MAX_VALUE
    )
    val maxPrice = maxOf(
        points.maxOf { it.priceCents },
        targetPriceCents ?: 0L
    )
    val range = (maxPrice - minPrice).coerceAtLeast(100L).toFloat()
    val paddedMin = minPrice - (range * 0.12f)
    val paddedMax = maxPrice + (range * 0.12f)
    val totalSpan = (paddedMax - paddedMin).coerceAtLeast(1f)

    val lineColor = EmeraldPrimary
    val gridColor = MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "90-Day Price History",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Low ${formatWholeCurrency(points.minOf { it.priceCents })} · High ${formatWholeCurrency(points.maxOf { it.priceCents })}",
                fontFamily = MonoFontFamily,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .padding(vertical = 4.dp)
        ) {
            val w = size.width
            val h = size.height
            val stepX = w / (points.size - 1).coerceAtLeast(1)

            // Horizontal dashed reference lines
            listOf(0.2f, 0.5f, 0.8f).forEach { fraction ->
                val y = h * fraction
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                )
            }

            // Optional target price threshold line
            if (targetPriceCents != null) {
                val targetY = h - (((targetPriceCents - paddedMin) / totalSpan) * h).coerceIn(0f, h)
                drawLine(
                    color = AmberGold,
                    start = Offset(0f, targetY),
                    end = Offset(w, targetY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                )
            }

            val coords = points.mapIndexed { idx, pt ->
                val x = idx * stepX
                val y = h - (((pt.priceCents - paddedMin) / totalSpan) * h).coerceIn(0f, h)
                Offset(x, y)
            }

            val fillPath = Path().apply {
                moveTo(coords.first().x, h)
                coords.forEach { lineTo(it.x, it.y) }
                lineTo(coords.last().x, h)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent)
                )
            )

            val strokePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    val prev = coords[i - 1]
                    val curr = coords[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }

            drawPath(
                path = strokePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Current latest point ring
            val last = coords.last()
            drawCircle(color = lineColor, radius = 6.dp.toPx(), center = last)
            drawCircle(color = surfaceColor, radius = 2.8.dp.toPx(), center = last)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("90d ago", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("45d ago", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Today", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = EmeraldPrimary)
        }
    }
}

@Composable
fun StoreBreakdownBars(
    entries: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    if (entries.isEmpty()) return
    val maxVal = entries.maxOf { it.second }.coerceAtLeast(1)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        entries.take(5).forEachIndexed { idx, (store, count) ->
            val ratio = (count.toFloat() / maxVal.toFloat()).coerceIn(0.08f, 1f)
            val barColor = if (idx == 0) EmeraldPrimary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = store,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth(0.28f),
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(barColor)
                    )
                }
                Text(
                    text = "$count",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
