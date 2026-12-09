package com.tooearly.alarm.mission.typing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooearly.alarm.R
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.ring.EmergencyButton
import com.tooearly.alarm.ui.theme.Accent
import com.tooearly.alarm.ui.theme.TextDim

@Composable
fun TypeMissionScreen(phrase: String, onSuccess: () -> Unit, onEmergency: () -> Unit) {
    var typed by remember { mutableStateOf("") }
    val ok = typed.trim().equals(phrase, ignoreCase = true)
    val bad = typed.isNotEmpty() && !phrase.startsWith(typed, ignoreCase = true)
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    NightBackground {
        Column(Modifier.fillMaxSize().systemBarsPadding().imePadding().padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                EmergencyButton(onFinished = onEmergency)
            }
            Spacer(Modifier.weight(1f))
            Text(stringResource(R.string.type_hint), color = TextDim, fontSize = 16.sp)
            Text(phrase, color = Accent, fontSize = 34.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 12.dp))
            OutlinedTextField(
                value = typed, onValueChange = { typed = it },
                isError = bad, singleLine = true,
                modifier = Modifier.fillMaxWidth().focusRequester(focus)
            )
            Text("${typed.length} / ${phrase.length}", color = TextDim, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(16.dp))
            Button(onClick = onSuccess, enabled = ok, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text(stringResource(R.string.type_done), fontSize = 18.sp)
            }
            Spacer(Modifier.weight(0.4f))
        }
    }
}
