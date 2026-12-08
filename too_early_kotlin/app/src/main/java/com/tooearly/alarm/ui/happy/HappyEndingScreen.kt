package com.tooearly.alarm.ui.happy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooearly.alarm.R
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.theme.Accent

@Composable
fun HappyEndingScreen(boy: String, girl: String, onClose: () -> Unit) {
    NightBackground {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("😊🛏️💤", fontSize = 80.sp)
            Text(stringResource(R.string.good_morning) + " $boy", fontSize = 28.sp,
                fontWeight = FontWeight.Bold, color = Accent, modifier = Modifier.padding(top = 16.dp))
            Text(stringResource(R.string.happy_line, girl), fontSize = 18.sp,
                textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 12.dp))
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text(stringResource(R.string.happy_close), fontSize = 18.sp)
            }
        }
    }
}
