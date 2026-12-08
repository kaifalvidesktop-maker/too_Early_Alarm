package com.tooearly.alarm.ui.ring

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooearly.alarm.R
import com.tooearly.alarm.alarm.RingState
import com.tooearly.alarm.ui.common.CatGif
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.theme.Accent
import com.tooearly.alarm.ui.theme.CardColor
import com.tooearly.alarm.ui.theme.Danger
import com.tooearly.alarm.util.ampm
import com.tooearly.alarm.util.clock12

@Composable
fun RingScreen(state: RingState.Ringing, onStart: () -> Unit) {
    val a = state.alarm
    val boy = a.boyName.ifBlank { stringResource(R.string.default_boy) }
    NightBackground {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(clock12(a.hour, a.minute), fontSize = 72.sp, fontWeight = FontWeight.Light, color = Accent)
                Text(ampm(a.hour), fontSize = 18.sp)
                Chip(stringResource(R.string.wakes_chip, boy), Modifier.padding(top = 12.dp))
            }
            CatGif(Modifier.size(220.dp))
            Chip(stringResource(R.string.alarm_tune))
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = Danger, contentColor = Color.White),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier.fillMaxWidth().height(64.dp)
            ) { Text(stringResource(R.string.start_mission), fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun Chip(text: String, modifier: Modifier = Modifier) {
    Surface(color = CardColor, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(text, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 15.sp)
    }
}
