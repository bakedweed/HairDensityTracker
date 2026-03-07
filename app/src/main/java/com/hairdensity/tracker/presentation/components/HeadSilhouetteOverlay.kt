package com.hairdensity.tracker.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.hairdensity.tracker.domain.model.PhotoAngle

@Composable
fun HeadSilhouetteOverlay(
    angle: PhotoAngle,
    onOvalBoundsCalculated: (Rect) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val overlayColor = Color(0x80000000)
    val silhouetteColor = Color.White
    val strokeWidth = 3f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Draw semi-transparent overlay
        drawRect(color = overlayColor)

        // Draw angle-specific head outline
        when (angle) {
            PhotoAngle.FRONT -> {
                // Front face outline - oval with forehead emphasis
                val cx = w / 2f
                val cy = h * 0.4f
                val rx = w * 0.28f
                val ry = h * 0.22f

                val ovalRect = Rect(cx - rx, cy - ry, cx + rx, cy + ry)
                onOvalBoundsCalculated(ovalRect)

                // Head oval
                drawOval(
                    color = silhouetteColor,
                    topLeft = Offset(cx - rx, cy - ry),
                    size = Size(rx * 2, ry * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Hairline indicator
                val hairlineY = cy - ry * 0.7f
                drawLine(
                    color = silhouetteColor.copy(alpha = 0.5f),
                    start = Offset(cx - rx * 0.6f, hairlineY),
                    end = Offset(cx + rx * 0.6f, hairlineY),
                    strokeWidth = strokeWidth * 0.7f,
                    cap = StrokeCap.Round
                )
            }

            PhotoAngle.CROWN -> {
                // Top-down view - oval for crown
                val cx = w / 2f
                val cy = h * 0.42f
                val rx = w * 0.3f
                val ry = h * 0.2f

                val ovalRect = Rect(cx - rx, cy - ry, cx + rx, cy + ry)
                onOvalBoundsCalculated(ovalRect)

                drawOval(
                    color = silhouetteColor,
                    topLeft = Offset(cx - rx, cy - ry),
                    size = Size(rx * 2, ry * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Crown target crosshair
                val crossSize = rx * 0.15f
                drawLine(
                    color = silhouetteColor.copy(alpha = 0.4f),
                    start = Offset(cx - crossSize, cy),
                    end = Offset(cx + crossSize, cy),
                    strokeWidth = strokeWidth * 0.5f
                )
                drawLine(
                    color = silhouetteColor.copy(alpha = 0.4f),
                    start = Offset(cx, cy - crossSize),
                    end = Offset(cx, cy + crossSize),
                    strokeWidth = strokeWidth * 0.5f
                )
            }

            PhotoAngle.LEFT_SIDE, PhotoAngle.RIGHT_SIDE -> {
                // Side profile outline
                val cx = w / 2f
                val cy = h * 0.4f
                val rx = w * 0.25f
                val ry = h * 0.22f

                val ovalRect = Rect(cx - rx, cy - ry, cx + rx, cy + ry)
                onOvalBoundsCalculated(ovalRect)

                // Side profile - slightly elongated oval
                drawOval(
                    color = silhouetteColor,
                    topLeft = Offset(cx - rx, cy - ry),
                    size = Size(rx * 2, ry * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Ear indicator
                val earX = if (angle == PhotoAngle.LEFT_SIDE) cx + rx * 0.85f else cx - rx * 0.85f
                drawCircle(
                    color = silhouetteColor.copy(alpha = 0.4f),
                    radius = rx * 0.12f,
                    center = Offset(earX, cy + ry * 0.1f),
                    style = Stroke(width = strokeWidth * 0.7f)
                )
            }

            PhotoAngle.PART_LINE -> {
                // Top-down view with center line for part
                val cx = w / 2f
                val cy = h * 0.42f
                val rx = w * 0.3f
                val ry = h * 0.18f

                val ovalRect = Rect(cx - rx, cy - ry, cx + rx, cy + ry)
                onOvalBoundsCalculated(ovalRect)

                drawOval(
                    color = silhouetteColor,
                    topLeft = Offset(cx - rx, cy - ry),
                    size = Size(rx * 2, ry * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Part line guide
                drawLine(
                    color = silhouetteColor.copy(alpha = 0.6f),
                    start = Offset(cx, cy - ry * 0.8f),
                    end = Offset(cx, cy + ry * 0.8f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
