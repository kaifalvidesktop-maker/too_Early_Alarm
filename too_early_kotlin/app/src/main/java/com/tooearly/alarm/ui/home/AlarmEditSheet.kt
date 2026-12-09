package com.tooearly.alarm.ui.home

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tooearly.alarm.R
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.MissionType
import com.tooearly.alarm.data.WakeMode
import com.tooearly.alarm.ui.theme.NightBottom

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlarmEditSheet(
    initial: AlarmModel,
    onDismiss: () -> Unit,
    onSave: (AlarmModel) -> Unit,
    onDelete: (() -> Unit)?,
    onTest: (AlarmModel) -> Unit
) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val tp = rememberTimePickerState(initial.hour, initial.minute, is24Hour = false)
    var boy by remember { mutableStateOf(initial.boyName) }
    var girl by remember { mutableStateOf(initial.girlName) }
    var mode by remember { mutableStateOf(initial.mode) }
    var missions by remember { mutableStateOf(initial.missions) }
    var days by remember { mutableStateOf(initial.days) }
    var cap by remember { mutableFloatStateOf(initial.maxVolumePercent.toFloat()) }
    var esc by remember { mutableStateOf(initial.escalate) }
    var sound by remember { mutableStateOf(initial.soundUri) }
    val ctx = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
        if (u != null) {
            runCatching { ctx.contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            sound = u.toString()
        }
    }
    val dayNames = stringArrayResource(R.array.day_short)

    fun build() = initial.copy(
        hour = tp.hour, minute = tp.minute, enabled = true, days = days, mode = mode,
        missions = missions, boyName = boy.trim(), girlName = girl.trim(),
        maxVolumePercent = cap.toInt(), escalate = esc, soundUri = sound
    )

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet, containerColor = NightBottom) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { TimePicker(tp) }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(boy, { boy = it }, singleLine = true, label = { Text(stringResource(R.string.boy_label)) }, modifier = Modifier.weight(1f))
                OutlinedTextField(girl, { girl = it }, singleLine = true, label = { Text(stringResource(R.string.girl_label)) }, modifier = Modifier.weight(1f))
            }

            ModePicker(mode) { mode = it }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    MissionType.SCAN to R.string.mission_scan,
                    MissionType.TYPE to R.string.mission_type,
                    MissionType.VOICE to R.string.mission_voice
                ).forEach { (m, label) ->
                    FilterChip(
                        selected = m in missions,
                        onClick = {
                            val n = if (m in missions) missions - m else missions + m
                            if (n.isNotEmpty()) missions = n
                        },
                        label = { Text(stringResource(label)) }
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                dayNames.forEachIndexed { i, n ->
                    val d = i + 1
                    FilterChip(selected = d in days, onClick = { days = if (d in days) days - d else days + d }, label = { Text(n) })
                }
            }
            Text(
                if (days.isEmpty()) stringResource(R.string.once) else if (days.size == 7) stringResource(R.string.everyday) else "",
                style = MaterialTheme.typography.bodySmall
            )

            if (mode == WakeMode.WHISPER || mode == WakeMode.EARPHONE_ONLY) {
                Text(stringResource(R.string.whisper_cap, cap.toInt()))
                Slider(cap, { cap = it }, valueRange = 5f..60f, steps = 10)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(esc, { esc = it })
                Text(stringResource(R.string.escalate), modifier = Modifier.padding(start = 12.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { picker.launch(arrayOf("audio/*")) }) { Text(stringResource(R.string.pick_sound)) }
                Text(
                    sound?.let { Uri.parse(it).lastPathSegment?.substringAfterLast('/') } ?: stringResource(R.string.sound_default),
                    Modifier.weight(1f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                if (sound != null) TextButton(onClick = { sound = null }) { Text("✕") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { onSave(build()) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.save)) }
                OutlinedButton(onClick = { onTest(build()) }) { Text(stringResource(R.string.test_10)) }
            }
            if (onDelete != null) {
                TextButton(onClick = onDelete) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
