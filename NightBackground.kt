package com.tooearly.alarm.ui.common

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.tooearly.alarm.ui.theme.NightBottom
import com.tooearly.alarm.ui.theme.NightTop
import kotlin.random.Random

@Composable
fun NightBackground(content: @Composable BoxScope.() -> Unit) {
    val t = rememberInfiniteTransition(label = "stars")
    val alpha by t.animateFloat(0.25f, 1f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "a")
    val stars = remember { List(40) { Triple(Random.nextFloat(), Random.nextFloat() * 0.6f, Random.nextFloat()) } }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(NightTop, NightBottom)))) {
        Canvas(Modifier.fillMaxSize()) {
            stars.forEach { (x, y, p) ->
                drawCircle(
                    Color.White.copy(alpha = (alpha * (0.4f + 0.6f * p)).coerceIn(0f, 1f)),
                    radius = 1.5f + 2f * p,
                    center = Offset(x * size.width, y * size.height)
                )
            }
        }
        content()
    }
}
