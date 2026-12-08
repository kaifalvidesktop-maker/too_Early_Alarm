package com.tooearly.alarm.ui.ring

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tooearly.alarm.R
import com.tooearly.alarm.mission.EMERGENCY_WAIT_SECONDS
import com.tooearly.alarm.ui.theme.TextDim
import kotlinx.coroutines.delay

/** "Emergency >" — escape hatch that only works after a 30 s wait (cancellable). */
@Composable
fun EmergencyButton(onFinished: () -> Unit, modifier: Modifier = Modifier) {
    var running by remember { mutableStateOf(false) }
    var left by remember { mutableIntStateOf(EMERGENCY_WAIT_SECONDS) }

    LaunchedEffect(running) {
        if (running) {
            left = EMERGENCY_WAIT_SECONDS
            while (left > 0) { delay(1000); left-- }
            running = false
            onFinished()
        }
    }

    if (!running) {
        TextButton(onClick = { running = true }, modifier = modifier) {
            Text(stringResource(R.string.emergency) + " >", color = TextDim)
        }
    } else {
        Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            Text("⏳ $left", color = TextDim, modifier = Modifier.padding(end = 4.dp))
            TextButton(onClick = { running = false }) { Text(stringResource(R.string.emergency_cancel)) }
        }
    }
}
