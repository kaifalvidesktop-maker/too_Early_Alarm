package com.tooearly.alarm.ui.story

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooearly.alarm.R
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.theme.Accent

private data class Scene(val art: String, val title: Int, val body: Int)

private val scenes = listOf(
    Scene("🌙🛏️😴", R.string.s1_t, R.string.s1_b),
    Scene("⏰", R.string.s2_t, R.string.s2_b),
    Scene("😡🫣🛏️", R.string.s3_t, R.string.s3_b),
    Scene("🥷🚶", R.string.s4_t, R.string.s4_b),
    Scene("💡📱", R.string.s5_t, R.string.s5_b),
    Scene("😊🛏️💤", R.string.s6_t, R.string.s6_b)
)

@Composable
fun StoryScreen(boy: String, girl: String, onFinish: () -> Unit) {
    var i by remember { mutableIntStateOf(0) }
    val t = rememberInfiniteTransition(label = "shake")
    val rot by t.animateFloat(-8f, 8f, infiniteRepeatable(tween(80), RepeatMode.Reverse), label = "r")
    val s = scenes[i]
    NightBackground {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Crossfade(i, label = "art") { idx ->
                    Text(scenes[idx].art, fontSize = 84.sp, modifier = Modifier.rotate(if (idx == 1) rot else 0f))
                }
            }
            Text(stringResource(s.title, boy, girl), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Accent)
            Text(stringResource(s.body, boy, girl), fontSize = 18.sp, textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 12.dp))
            Button(
                onClick = { if (i < scenes.lastIndex) i++ else onFinish() },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(stringResource(if (i < scenes.lastIndex) R.string.next_scene else R.string.story_finish), fontSize = 18.sp)
            }
        }
    }
}
