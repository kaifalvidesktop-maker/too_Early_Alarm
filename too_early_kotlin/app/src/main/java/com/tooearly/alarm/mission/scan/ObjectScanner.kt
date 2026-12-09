package com.tooearly.alarm.mission.scan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.RectF
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.objectdetector.ObjectDetector

/** COCO detector (assets/efficientdet_lite0.tflite). Needs 3 consecutive hits. */
class ObjectScanner(ctx: Context, var wanted: Set<String>, private val minScore: Float = 0.45f) {
    private var hits = 0
    private val detector: ObjectDetector? = runCatching {
        ObjectDetector.createFromOptions(
            ctx,
            ObjectDetector.ObjectDetectorOptions.builder()
                .setBaseOptions(BaseOptions.builder().setModelAssetPath(MODEL).build())
                .setRunningMode(RunningMode.IMAGE)
                .setScoreThreshold(minScore)
                .setMaxResults(5)
                .build()
        )
    }.getOrNull()

    /** onBox gets a rect normalised to 0..1 (or null). */
    fun analyze(image: ImageProxy, onBox: (RectF?) -> Unit, onHit: () -> Unit) {
        val d = detector
        if (d == null) { image.close(); return }
        try {
            var bmp = Bitmap.createBitmap(image.width, image.height, Bitmap.Config.ARGB_8888)
            bmp.copyPixelsFromBuffer(image.planes[0].buffer)
            val rot = image.imageInfo.rotationDegrees
            if (rot != 0) bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(rot.toFloat()) }, true)

            val found = d.detect(BitmapImageBuilder(bmp).build()).detections().firstNotNullOfOrNull { det ->
                val c = det.categories().firstOrNull()
                if (c != null && c.categoryName() in wanted && c.score() >= minScore) det.boundingBox() else null
            }
            if (found != null) {
                hits++
                onBox(RectF(found.left / bmp.width, found.top / bmp.height, found.right / bmp.width, found.bottom / bmp.height))
                if (hits >= 3) { hits = 0; onHit() }
            } else {
                hits = 0
                onBox(null)
            }
        } catch (_: Exception) {
            onBox(null)
        } finally {
            image.close()
        }
    }

    fun close() { runCatching { detector?.close() } }

    companion object {
        const val MODEL = "efficientdet_lite0.tflite"
        fun available(ctx: Context): Boolean = runCatching { ctx.assets.list("")?.contains(MODEL) == true }.getOrDefault(false)
    }
}
