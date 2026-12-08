package com.tooearly.alarm.ui.ring

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tooearly.alarm.R
import com.tooearly.alarm.alarm.AlarmController
import com.tooearly.alarm.alarm.RingState
import com.tooearly.alarm.mission.MissionHost
import com.tooearly.alarm.ui.happy.HappyEndingScreen
import com.tooearly.alarm.ui.theme.TooEarlyTheme

class RingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()
        // Back is ignored: the alarm can only be dismissed via a mission / emergency wait.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {}
        })
        setContent { TooEarlyTheme { RingRoot(onFinish = { finish() }) } }
    }
}

@Composable
private fun RingRoot(onFinish: () -> Unit) {
    val ctx = LocalContext.current
    val s by AlarmController.state.collectAsStateWithLifecycle()
    when (val st = s) {
        RingState.Idle -> LaunchedEffect(Unit) { onFinish() }
        is RingState.Ringing -> RingScreen(st) { AlarmController.startMissions(ctx) }
        is RingState.Mission -> MissionHost(
            st,
            onPassed = { AlarmController.missionPassed() },
            onEmergency = { AlarmController.emergencyDismiss(ctx) }
        )
        is RingState.Done -> HappyEndingScreen(
            boy = st.alarm.boyName.ifBlank { stringResource(R.string.default_boy) },
            girl = st.alarm.girlName.ifBlank { stringResource(R.string.default_girl) }
        ) { AlarmController.reset(); onFinish() }
    }
}
