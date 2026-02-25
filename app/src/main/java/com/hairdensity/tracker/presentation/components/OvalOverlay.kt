package com.hairdensity.tracker.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp

/**
 * Camera viewfinder oval overlay.
 * Draws a semi-transparent dark overlay with an oval cutout in the center.
 * The oval guides the user to position their crown correctly.
 *
 * @param ovalWidthFraction Width of oval as fraction of screen width (0..1)
 * @param ovalHeightFraction Height of oval as fraction of screen height (0..1)
 * @param onOvalBoundsCalculated Callback with the oval bounds for analysis ROI
 */
@Composable
fun OvalOverlay(
    modifier: Modifier = Modifier,
    ovalWidthFraction: Float = 0.7f,
    ovalHeightFraction: Float = 0.45f,
    overlayColor: Color = Color.Black.copy(alpha = 0.6f),
    borderColor: Color = Color.White,
    onOvalBoundsCalculated: ((Rect) -> Unit)? = null
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val ovalWidth = size.width * ovalWidthFraction
        val ovalHeight = size.height * ovalHeightFraction
        val ovalLeft = (size.width - ovalWidth) / 2
        val ovalTop = (size.height - ovalHeight) / 2

        val ovalRect = Rect(
            offset = Offset(ovalLeft, ovalTop),
            size = Size(ovalWidth, ovalHeight)
        )

        // Report oval bounds
        onOvalBoundsCalculated?.invoke(ovalRect)

        // Create oval path for cutout
        val ovalPath = Path().apply {
            addOval(ovalRect)
        }

        // Draw semi-transparent overlay with oval hole
        clipPath(ovalPath, clipOp = ClipOp.Difference) {
            drawRect(color = overlayColor)
        }

        // Draw oval border
        drawOval(
            color = borderColor,
            topLeft = Offset(ovalLeft, ovalTop),
            size = Size(ovalWidth, ovalHeight),
            style = Stroke(width = 2.dp.toPx())
        )

        // Draw corner markers for better guidance
        val markerLength = 20.dp.toPx()
        val markerStroke = Stroke(width = 3.dp.toPx())

        // Top center marker
        drawLine(
            color = borderColor,
            start = Offset(size.width / 2, ovalTop - 10.dp.toPx()),
            end = Offset(size.width / 2, ovalTop + markerLength),
            strokeWidth = markerStroke.width
        )

        // Bottom center marker
        drawLine(
            color = borderColor,
            start = Offset(size.width / 2, ovalTop + ovalHeight - markerLength),
            end = Offset(size.width / 2, ovalTop + ovalHeight + 10.dp.toPx()),
            strokeWidth = markerStroke.width
        )
    }
}
