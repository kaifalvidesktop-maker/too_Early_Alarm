package com.tooearly.alarm.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer

class AlarmRepository(context: Context) {
    private val ds = context.applicationContext.appDataStore
    private val key = stringPreferencesKey("alarms_json")
    private val ser = ListSerializer(AlarmModel.serializer())

    private fun decode(s: String?): List<AlarmModel> =
        s?.let { runCatching { AlarmJson.decodeFromString(ser, it) }.getOrNull() } ?: emptyList()

    val alarms: Flow<List<AlarmModel>> = ds.data.map { decode(it[key]) }

    suspend fun get(id: Int): AlarmModel? = alarms.first().firstOrNull { it.id == id }
    suspend fun upsert(alarm: AlarmModel) = write { l -> l.filterNot { it.id == alarm.id } + alarm }
    suspend fun delete(id: Int) = write { l -> l.filterNot { it.id == id } }
    suspend fun nextId(): Int = (alarms.first().maxOfOrNull { it.id } ?: 0) + 1

    private suspend fun write(f: (List<AlarmModel>) -> List<AlarmModel>) {
        ds.edit { p ->
            val out = f(decode(p[key])).sortedBy { it.hour * 60 + it.minute }
            p[key] = AlarmJson.encodeToString(ser, out)
        }
    }
}
