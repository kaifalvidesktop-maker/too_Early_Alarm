package com.tooearly.alarm

import android.Manifest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooearly.alarm.alarm.AlarmScheduler
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.AlarmRepository
import com.tooearly.alarm.data.MissionType
import com.tooearly.alarm.data.WakeMode
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.common.rememberAskPermissions
import com.tooearly.alarm.ui.theme.Accent
import com.tooearly.alarm.ui.theme.TooEarlyTheme
import com.tooearly.alarm.util.Permissions
import kotlinx.coroutines.launch
import java.time.LocalTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TooEarlyTheme { DevScreen() } }   // replaced by NavGraph/HomeScreen in P5
    }
}

@Composable
private fun modeLabel(m: WakeMode) = stringResource(
    when (m) {
        WakeMode.VIBRATION_ONLY -> R.string.mode_vib
        WakeMode.WHISPER -> R.string.mode_whisper
        WakeMode.SILENT_WAVE -> R.string.mode_silent
        WakeMode.EARPHONE_ONLY -> R.string.mode_ear
    }
)

@Composable
private fun DevScreen() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val ask = rememberAskPermissions()
    var mode by remember { mutableStateOf(WakeMode.WHISPER) }
    val done = stringResource(R.string.dev_done)

    NightBackground {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("😴 " + stringResource(R.string.app_name), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Accent)
            Text(stringResource(R.string.dev_title))
            WakeMode.entries.forEach { m ->
                Row(Modifier.fillMaxWidth().clickable { mode = m }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = mode == m, onClick = { mode = m })
                    Text(modeLabel(m))
                }
            }
            Button(onClick = { ask(Permissions.needed(ctx).filter { it == Manifest.permission.POST_NOTIFICATIONS }) },
                modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dev_perm)) }
            Button(onClick = { Permissions.fullScreenSettings(ctx)?.takeIf { !Permissions.canFullScreen(ctx) }?.let(ctx::startActivity) },
                modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dev_fs)) }
            Button(onClick = {
                AlarmScheduler.scheduleTest(ctx, AlarmModel(0, 0, 0, mode = mode, missions = setOf(MissionType.TYPE)))
                Toast.makeText(ctx, done, Toast.LENGTH_LONG).show()
            }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dev_test)) }
            Button(onClick = {
                scope.launch {
                    val repo = AlarmRepository(ctx)
                    val t = LocalTime.now().plusMinutes(1)
                    val a = AlarmModel(repo.nextId(), t.hour, t.minute, mode = mode, missions = setOf(MissionType.TYPE))
                    repo.upsert(a)
                    AlarmScheduler.schedule(ctx, a)
                    Toast.makeText(ctx, done, Toast.LENGTH_LONG).show()
                }
            }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.dev_set1)) }
        }
    }
}
