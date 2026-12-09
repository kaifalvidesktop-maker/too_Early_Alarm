package com.tooearly.alarm.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.tooearly.alarm.R
import com.tooearly.alarm.mission.scan.ObjectScanner
import com.tooearly.alarm.ui.common.NightBackground
import com.tooearly.alarm.ui.common.OnResume
import com.tooearly.alarm.ui.theme.Accent
import com.tooearly.alarm.ui.theme.CardColor
import com.tooearly.alarm.util.Battery
import com.tooearly.alarm.util.Permissions

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    OnResume { tick++ }
    @Suppress("UNUSED_EXPRESSION") tick   // re-read statuses after returning from system settings

    fun has(p: String) = ContextCompat.checkSelfPermission(ctx, p) == PackageManager.PERMISSION_GRANTED
    val battery = Battery.isIgnoring(ctx)

    NightBackground {
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
            Text("⚙️ " + stringResource(R.string.settings_title), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Accent)

            Card {
                Text(stringResource(if (battery) R.string.battery_ok else R.string.battery_bad))
                if (!battery) Button(onClick = { ctx.startActivity(Battery.requestIntent(ctx)) }) {
                    Text(stringResource(R.string.battery_btn))
                }
            }

            Card {
                if (Build.VERSION.SDK_INT >= 33) Status(R.string.perm_notif, has(Manifest.permission.POST_NOTIFICATIONS))
                Status(R.string.perm_fs, Permissions.canFullScreen(ctx))
                Status(R.string.perm_cam, has(Manifest.permission.CAMERA))
                Status(R.string.perm_mic, has(Manifest.permission.RECORD_AUDIO))
                Status(R.string.model_scan, ObjectScanner.available(ctx))
                Button(onClick = { ctx.startActivity(Battery.appSettingsIntent(ctx)) }) {
                    Text(stringResource(R.string.open_app_settings))
                }
            }
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Surface(color = CardColor, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { content() }
    }
}

@Composable
private fun Status(label: Int, ok: Boolean) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(label), Modifier.weight(1f))
        Text(if (ok) "✅" else "❌")
    }
}
