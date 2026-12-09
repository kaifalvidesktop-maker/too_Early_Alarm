package com.tooearly.alarm.ui.home

import android.Manifest
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tooearly.alarm.R
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.MissionType
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.common.rememberAskPermissions
import com.tooearly.alarm.ui.theme.Accent
import com.tooearly.alarm.ui.theme.CardColor
import com.tooearly.alarm.ui.theme.NightTop
import com.tooearly.alarm.ui.theme.TextDim
import com.tooearly.alarm.util.Permissions
import com.tooearly.alarm.util.ampm
import com.tooearly.alarm.util.clock12

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: HomeViewModel, onOpenStory: () -> Unit, onOpenSettings: () -> Unit) {
    val ctx = LocalContext.current
    val ui by vm.ui.collectAsStateWithLifecycle()
    val ask = rememberAskPermissions()
    var editing by remember { mutableStateOf<AlarmModel?>(null) }
    var fsOk by remember { mutableStateOf(Permissions.canFullScreen(ctx)) }

    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val o = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) fsOk = Permissions.canFullScreen(ctx) }
        owner.lifecycle.addObserver(o)
        onDispose { owner.lifecycle.removeObserver(o) }
    }

    NightBackground {
        Box(Modifier.fillMaxSize().systemBarsPadding()) {
            LazyColumn(
                contentPadding = PaddingValues(20.dp, 20.dp, 20.dp, 110.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("😴 " + stringResource(R.string.app_name), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Accent)
                        Text(stringResource(R.string.tagline), color = TextDim, textAlign = TextAlign.Center)
                        Row {
                            TextButton(onClick = onOpenStory) { Text(stringResource(R.string.story_btn)) }
                            TextButton(onClick = onOpenSettings) { Text("⚙️ " + stringResource(R.string.settings_title)) }
                        }
                    }
                }
                if (!fsOk) item {
                    Surface(color = CardColor, shape = RoundedCornerShape(20.dp)) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.fs_warn), Modifier.weight(1f), fontSize = 13.sp)
                            TextButton(onClick = { Permissions.fullScreenSettings(ctx)?.let(ctx::startActivity) }) {
                                Text(stringResource(R.string.fs_btn))
                            }
                        }
                    }
                }
                if (ui.loaded && ui.alarms.isEmpty()) item {
                    Text(stringResource(R.string.home_empty), color = TextDim, modifier = Modifier.padding(top = 40.dp).fillMaxWidth(), textAlign = TextAlign.Center)
                }
                items(ui.alarms, key = { it.id }) { a ->
                    AlarmCard(a, onClick = { editing = a }, onToggle = { vm.toggle(a) })
                }
            }
            FloatingActionButton(
                onClick = { editing = AlarmModel(0, 5, 0, missions = setOf(MissionType.SCAN, MissionType.TYPE)) },
                containerColor = Accent, contentColor = NightTop,
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
            ) { Text("+", fontSize = 28.sp) }
        }
    }

    editing?.let { a ->
        AlarmEditSheet(
            initial = a,
            onDismiss = { editing = null },
            onSave = { s ->
                vm.save(s)
                ask(Permissions.needed(ctx).filter { p ->
                    p == Manifest.permission.POST_NOTIFICATIONS ||
                        (p == Manifest.permission.CAMERA && MissionType.SCAN in s.missions) ||
                        (p == Manifest.permission.RECORD_AUDIO && MissionType.VOICE in s.missions)
                })
                editing = null
            },
            onDelete = if (a.id != 0) ({ vm.delete(a); editing = null }) else null,
            onTest = { vm.test(it) }
        )
    }
}

@Composable
private fun AlarmCard(a: AlarmModel, onClick: () -> Unit, onToggle: () -> Unit) {
    val boy = a.boyName.ifBlank { stringResource(R.string.default_boy) }
    val girl = a.girlName.ifBlank { stringResource(R.string.default_girl) }
    val names = stringArrayResource(R.array.day_short)
    val days = when {
        a.days.isEmpty() -> stringResource(R.string.once)
        a.days.size == 7 -> stringResource(R.string.everyday)
        else -> a.days.sorted().joinToString(" ") { names[it - 1] }
    }
    Surface(color = CardColor, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(clock12(a.hour, a.minute), fontSize = 40.sp, fontWeight = FontWeight.Light, color = if (a.enabled) Accent else TextDim)
                    Text(" " + ampm(a.hour), modifier = Modifier.padding(bottom = 6.dp))
                }
                Text("🧑 $boy • 👧 $girl 💤", color = TextDim, fontSize = 13.sp)
                Text("$days  ${modeEmoji(a.mode)}", color = TextDim, fontSize = 13.sp)
            }
            Switch(a.enabled, { onToggle() })
        }
    }
}
