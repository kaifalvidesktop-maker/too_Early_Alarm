package com.tooearly.alarm.mission.scan

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.tooearly.alarm.R
import com.tooearly.alarm.mission.ScanTarget
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.common.rememberAskPermissions
import com.tooearly.alarm.ui.ring.EmergencyButton
import kotlinx.coroutines.delay

@Composable
fun ScanMissionScreen(target: ScanTarget, seconds: Int = 30, onSuccess: () -> Unit, onEmergency: () -> Unit) {
    val ctx = LocalContext.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val ask = rememberAskPermissions { granted = it[Manifest.permission.CAMERA] == true }
    LaunchedEffect(Unit) { if (!granted) ask(listOf(Manifest.permission.CAMERA)) }

    var cur by remember { mutableStateOf(target) }
    var left by remember { mutableIntStateOf(seconds) }
    var box by remember { mutableStateOf<RectF?>(null) }
    var done by remember { mutableStateOf(false) }
    val scanner = remember { ObjectScanner(ctx, target.labels) }
    DisposableEffect(Unit) { onDispose { scanner.close() } }
    scanner.wanted = cur.labels
    val success by rememberUpdatedState(onSuccess)

    // after the countdown the target changes (the alarm is never dismissed by timeout)
    LaunchedEffect(cur) {
        left = seconds
        while (left > 0) { delay(1000); left-- }
        cur = ScanTarget.entries.first { it != cur }
    }

    NightBackground {
        if (granted) {
            CameraPreview(Modifier.fillMaxSize()) { img ->
                scanner.analyze(img, { box = it }, {
                    if (!done) { done = true; Handler(Looper.getMainLooper()).post { success() } }
                })
            }
            Canvas(Modifier.fillMaxSize()) {
                box?.let {
                    drawRect(
                        Color(0xFF3DDC84),
                        topLeft = Offset(it.left * size.width, it.top * size.height),
                        size = Size(it.width() * size.width, it.height() * size.height),
                        style = Stroke(8f)
                    )
                }
            }
        }
        Column(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Chip("⏱ $left")
                EmergencyButton(onFinished = onEmergency)
            }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Chip(stringResource(R.string.scan_find))
                Text(stringResource(cur.titleRes), fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.White)
                if (!granted) {
                    Text(stringResource(R.string.scan_need_cam), color = Color.White)
                    Button(onClick = { ask(listOf(Manifest.permission.CAMERA)) }) { Text(stringResource(R.string.scan_grant)) }
                }
            }
            Chip(stringResource(cur.hintRes), Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun Chip(text: String, modifier: Modifier = Modifier) {
    Surface(color = Color(0x99000000), shape = RoundedCornerShape(50), modifier = modifier) {
        Text(text, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), fontSize = 15.sp)
    }
}
