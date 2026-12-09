package com.tooearly.alarm.mission.voice

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.tooearly.alarm.R
import com.tooearly.alarm.ui.common.rememberAskPermissions
import com.tooearly.alarm.ui.ring.EmergencyButton
import com.tooearly.alarm.util.speechMatches
import kotlinx.coroutines.delay

private enum class VStatus { WAIT, LISTEN, AGAIN }

@Composable
fun VoiceMissionScreen(words: List<String>, onSuccess: () -> Unit, onEmergency: () -> Unit) {
    val ctx = LocalContext.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    val ask = rememberAskPermissions { granted = it[Manifest.permission.RECORD_AUDIO] == true }
    LaunchedEffect(Unit) { if (!granted) ask(listOf(Manifest.permission.RECORD_AUDIO)) }

    val target = remember { words.random() }
    var beat by remember { mutableIntStateOf(0) }
    var go by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf(VStatus.WAIT) }
    val success by rememberUpdatedState(onSuccess)
    val engine = remember { BeatEngine(90) }

    LaunchedEffect(Unit) { engine.ticks().collect { beat = it } }
    LaunchedEffect(Unit) { delay(1200); go = false }

    DisposableEffect(granted, go) {
        if (!granted || go) return@DisposableEffect onDispose {}
        val sr = SpeechRecognizer.createSpeechRecognizer(ctx)
        val h = Handler(Looper.getMainLooper())
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        var alive = true
        var passed = false

        fun listen() { if (alive) { status = VStatus.LISTEN; sr.startListening(intent) } }
        fun retry() { status = VStatus.AGAIN; h.postDelayed({ listen() }, 700) }
        fun check(b: Bundle?): Boolean =
            b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.any { speechMatches(it, target) } == true
        fun pass() { if (!passed) { passed = true; success() } }

        sr.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) { if (check(results)) pass() else retry() }
            override fun onPartialResults(partialResults: Bundle?) { if (check(partialResults)) pass() }
            override fun onError(error: Int) { retry() }
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        listen()
        onDispose { alive = false; h.removeCallbacksAndMessages(null); sr.destroy() }
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF1B3BD6))) {
        Column(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { EmergencyButton(onFinished = onEmergency) }
            Text(stringResource(R.string.voice_title), color = Color.White, fontSize = 20.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text(
                stringResource(when (status) {
                    VStatus.WAIT -> R.string.voice_wait
                    VStatus.LISTEN -> R.string.voice_listen
                    VStatus.AGAIN -> R.string.voice_again
                }),
                color = Color(0xFFCFD8FF), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
            words.chunked(4).forEachIndexed { r, row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEachIndexed { c, w ->
                        val idx = r * 4 + c
                        val isTarget = w == target
                        val onBeat = beat % words.size == idx
                        Surface(
                            color = when {
                                isTarget && beat % 2 == 0 -> Color(0xFFFFC857)
                                onBeat -> Color(0x55FFFFFF)
                                else -> Color(0x2EFFFFFF)
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(w, color = if (isTarget && beat % 2 == 0) Color(0xFF0B1330) else Color.White,
                                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        }
        if (go) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.voice_go), color = Color(0xFFFFC857), fontSize = 96.sp, fontWeight = FontWeight.Black)
        }
    }
}
