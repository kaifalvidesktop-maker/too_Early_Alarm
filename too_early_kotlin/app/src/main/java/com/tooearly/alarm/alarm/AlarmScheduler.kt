package com.tooearly.alarm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.tooearly.alarm.MainActivity
import com.tooearly.alarm.data.AlarmJson
import com.tooearly.alarm.data.AlarmModel
import java.time.Instant
import java.time.ZoneId

object AlarmScheduler {
    const val ACTION = "com.tooearly.alarm.FIRE"
    const val EXTRA_ID = "alarm_id"
    const val EXTRA_TEST_JSON = "test_json"
    private const val TEST_ID = 0   // real alarm ids start at 1

    private fun am(ctx: Context) = ctx.getSystemService(AlarmManager::class.java)

    private fun fireIntent(ctx: Context, id: Int, testJson: String? = null): PendingIntent {
        val i = Intent(ctx, AlarmReceiver::class.java).setAction(ACTION).putExtra(EXTRA_ID, id)
        if (testJson != null) i.putExtra(EXTRA_TEST_JSON, testJson)
        return PendingIntent.getBroadcast(ctx, id, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun showIntent(ctx: Context) = PendingIntent.getActivity(
        ctx, 0, Intent(ctx, MainActivity::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun schedule(ctx: Context, a: AlarmModel) {
        if (!a.enabled) { cancel(ctx, a.id); return }
        am(ctx).setAlarmClock(AlarmManager.AlarmClockInfo(nextTriggerMillis(a), showIntent(ctx)), fireIntent(ctx, a.id))
    }

    fun scheduleTest(ctx: Context, a: AlarmModel, delayMs: Long = 10_000L) {
        val json = AlarmJson.encodeToString(AlarmModel.serializer(), a)
        am(ctx).setAlarmClock(
            AlarmManager.AlarmClockInfo(System.currentTimeMillis() + delayMs, showIntent(ctx)),
            fireIntent(ctx, TEST_ID, json)
        )
    }

    fun cancel(ctx: Context, id: Int) = am(ctx).cancel(fireIntent(ctx, id))

    fun rescheduleAll(ctx: Context, list: List<AlarmModel>) =
        list.filter { it.enabled }.forEach { schedule(ctx, it) }

    fun nextTriggerMillis(a: AlarmModel, now: Long = System.currentTimeMillis()): Long {
        val zone = ZoneId.systemDefault()
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        for (i in 0L..7L) {
            val d = today.plusDays(i)
            val t = d.atTime(a.hour, a.minute).atZone(zone).toInstant().toEpochMilli()
            if (t > now && (a.days.isEmpty() || d.dayOfWeek.value in a.days)) return t
        }
        return now + 24L * 60 * 60 * 1000
    }
}
