package com.tooearly.alarm.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "tooearly")

object SettingsStore {
    private val STORY = booleanPreferencesKey("story_seen")
    private val ACTIVE = intPreferencesKey("active_alarm_id")

    fun storySeen(ctx: Context): Flow<Boolean> = ctx.appDataStore.data.map { it[STORY] ?: false }
    suspend fun setStorySeen(ctx: Context, v: Boolean = true) { ctx.appDataStore.edit { it[STORY] = v } }
    suspend fun activeAlarmId(ctx: Context): Int? = ctx.appDataStore.data.first()[ACTIVE]
    suspend fun setActiveAlarmId(ctx: Context, id: Int?) {
        ctx.appDataStore.edit { if (id == null) it.remove(ACTIVE) else it[ACTIVE] = id }
    }
}
