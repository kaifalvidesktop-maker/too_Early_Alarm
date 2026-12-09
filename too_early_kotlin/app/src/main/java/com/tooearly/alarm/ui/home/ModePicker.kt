package com.tooearly.alarm.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooearly.alarm.R
import com.tooearly.alarm.data.WakeMode
import com.tooearly.alarm.ui.theme.Accent
import com.tooearly.alarm.ui.theme.CardColor
import com.tooearly.alarm.ui.theme.TextDim

fun modeEmoji(m: WakeMode) = when (m) {
    WakeMode.VIBRATION_ONLY -> "📳"
    WakeMode.WHISPER -> "🤫"
    WakeMode.SILENT_WAVE -> "🌙"
    WakeMode.EARPHONE_ONLY -> "🎧"
}

@Composable
fun ModePicker(selected: WakeMode, onSelect: (WakeMode) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WakeMode.entries.forEach { m ->
            val (t, d) = when (m) {
                WakeMode.VIBRATION_ONLY -> R.string.mode_vib to R.string.mode_vib_d
                WakeMode.WHISPER -> R.string.mode_whisper to R.string.mode_whisper_d
                WakeMode.SILENT_WAVE -> R.string.mode_silent to R.string.mode_silent_d
                WakeMode.EARPHONE_ONLY -> R.string.mode_ear to R.string.mode_ear_d
            }
            val sel = m == selected
            Surface(
                color = if (sel) Accent.copy(alpha = 0.2f) else CardColor,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().clickable { onSelect(m) }
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(modeEmoji(m), fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(t), fontWeight = FontWeight.Bold)
                        Text(stringResource(d), color = TextDim, fontSize = 13.sp)
                    }
                    if (sel) Text("✔", color = Accent)
                }
            }
        }
    }
}
