package com.tooearly.alarm.mission

import com.tooearly.alarm.R

/** labels = COCO class names (MediaPipe EfficientDet). Used from P6. */
enum class ScanTarget(val titleRes: Int, val hintRes: Int, val labels: Set<String>) {
    GLASS(R.string.t_glass, R.string.h_glass, setOf("cup", "wine glass", "bottle")),
    BRUSH(R.string.t_brush, R.string.h_brush, setOf("toothbrush"))
}
