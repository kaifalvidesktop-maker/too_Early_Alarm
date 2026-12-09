package com.tooearly.alarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tooearly.alarm.data.AlarmJson
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.AlarmRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val app = ctx.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val testJson = intent.getStringExtra(AlarmScheduler.EXTRA_TEST_JSON)
                if (testJson != null) {
                    AlarmController.onFired(app, AlarmJson.decodeFromString(AlarmModel.serializer(), testJson), isTest = true)
                } else {
                    val repo = AlarmRepository(app)
                    val a = repo.get(intent.getIntExtra(AlarmScheduler.EXTRA_ID, -1)) ?: return@launch
                    if (!a.enabled) return@launch
                    AlarmController.onFired(app, a)
                    if (a.days.isEmpty()) repo.upsert(a.copy(enabled = false)) else AlarmScheduler.schedule(app, a)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
