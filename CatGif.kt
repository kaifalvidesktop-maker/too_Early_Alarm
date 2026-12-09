package com.tooearly.alarm.ui.common

import android.os.Build
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder

/** Shows assets/cat.gif (user-supplied). Falls back to a bouncing 🐱. */
@Composable
fun CatGif(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val has = remember { runCatching { ctx.assets.list("")?.contains("cat.gif") == true }.getOrDefault(false) }
    if (has) {
        val loader = remember {
            ImageLoader.Builder(ctx).components {
                if (Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory()) else add(GifDecoder.Factory())
            }.build()
        }
        AsyncImage(
            model = "file:///android_asset/cat.gif",
            imageLoader = loader,
            contentDescription = null,
            modifier = modifier
        )
    } else {
        val t = rememberInfiniteTransition(label = "bounce")
        val dy by t.animateFloat(0f, -24f, infiniteRepeatable(tween(400), RepeatMode.Reverse), label = "dy")
        Box(modifier, contentAlignment = Alignment.Center) {
            Text("🐱", fontSize = 96.sp, modifier = Modifier.offset(y = dy.dp))
        }
    }
}
