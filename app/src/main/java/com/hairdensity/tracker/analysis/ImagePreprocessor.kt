package com.hairdensity.tracker.analysis

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF

/**
 * Preprocesses the camera image by cropping to the oval region of interest
 * and resizing to a standard analysis resolution.
 */
object ImagePreprocessor {

    /**
     * Crop the bitmap to the bounding rectangle of the oval and create
     * an oval-masked version for analysis.
     *
     * @param bitmap Full camera photo
     * @param ovalRect Oval bounds in bitmap-pixel coordinates
     * @param targetSize Target dimension for the output (square)
     * @return Pair of (croppedBitmap, ovalMaskBitmap) both at targetSize
     */
    fun cropAndMask(
        bitmap: Bitmap,
        ovalRect: RectF,
        targetSize: Int = AnalysisConfig.TARGET_SIZE
    ): Pair<Bitmap, Bitmap> {
        // Clamp oval to bitmap bounds
        val left = ovalRect.left.toInt().coerceIn(0, bitmap.width - 1)
        val top = ovalRect.top.toInt().coerceIn(0, bitmap.height - 1)
        val right = ovalRect.right.toInt().coerceIn(left + 1, bitmap.width)
        val bottom = ovalRect.bottom.toInt().coerceIn(top + 1, bitmap.height)
        val width = right - left
        val height = bottom - top

        // Crop to bounding rectangle
        val cropped = Bitmap.createBitmap(bitmap, left, top, width, height)

        // Scale to target size
        val scaled = Bitmap.createScaledBitmap(cropped, targetSize, targetSize, true)
        if (cropped != scaled) cropped.recycle()

        // Create oval mask (white oval on black background)
        val mask = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
        val maskCanvas = Canvas(mask)
        maskCanvas.drawColor(Color.BLACK)
        val ovalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        maskCanvas.drawOval(
            RectF(0f, 0f, targetSize.toFloat(), targetSize.toFloat()),
            ovalPaint
        )

        return Pair(scaled, mask)
    }

    /**
     * Apply oval mask to a bitmap — pixels outside the oval become transparent/black.
     */
    fun applyMask(source: Bitmap, mask: Bitmap): Bitmap {
        val result = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        canvas.drawBitmap(source, 0f, 0f, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
        canvas.drawBitmap(mask, 0f, 0f, paint)

        return result
    }
}
