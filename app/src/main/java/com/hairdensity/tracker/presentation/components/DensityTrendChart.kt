package com.hairdensity.tracker.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.hairdensity.tracker.domain.model.TrendDataPoint
import com.hairdensity.tracker.presentation.theme.DensityHigh
import com.hairdensity.tracker.presentation.theme.DensityMedium

@Composable
fun DensityTrendChart(
    dataPoints: List<TrendDataPoint>,
    modifier: Modifier = Modifier,
    title: String = "Density Over Time"
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )

            if (dataPoints.size >= 2) {
                val lineColor = MaterialTheme.colorScheme.primary
                val gridColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                val dotColor = DensityHigh

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(top = 16.dp)
                ) {
                    val paddingLeft = 40.dp.toPx()
                    val paddingBottom = 24.dp.toPx()
                    val chartWidth = size.width - paddingLeft - 16.dp.toPx()
                    val chartHeight = size.height - paddingBottom - 8.dp.toPx()

                    val minDensity = (dataPoints.minOf { it.densityPercentage } - 5).coerceAtLeast(0.0)
                    val maxDensity = (dataPoints.maxOf { it.densityPercentage } + 5).coerceAtMost(100.0)
                    val range = (maxDensity - minDensity).coerceAtLeast(10.0)

                    // Draw horizontal grid lines
                    val gridLines = 4
                    for (i in 0..gridLines) {
                        val y = 8.dp.toPx() + chartHeight * (1f - i.toFloat() / gridLines)
                        drawLine(
                            color = gridColor,
                            start = Offset(paddingLeft, y),
                            end = Offset(size.width - 16.dp.toPx(), y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Calculate point positions
                    val points = dataPoints.mapIndexed { index, point ->
                        val x = paddingLeft + chartWidth * index / (dataPoints.size - 1).coerceAtLeast(1)
                        val normalizedY = ((point.densityPercentage - minDensity) / range).toFloat()
                        val y = 8.dp.toPx() + chartHeight * (1f - normalizedY)
                        Offset(x, y)
                    }

                    // Draw line path
                    if (points.size >= 2) {
                        val path = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(
                                width = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    // Draw dots
                    points.forEach { point ->
                        drawCircle(
                            color = dotColor,
                            radius = 5.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 3.dp.toPx(),
                            center = point
                        )
                    }
                }

                // Min/Max labels
                Text(
                    text = "${dataPoints.first().densityPercentage.toInt()}% → ${dataPoints.last().densityPercentage.toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            } else {
                Text(
                    text = "Take at least 2 measurements to see your trend chart",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}
