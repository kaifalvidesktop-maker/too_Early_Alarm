package com.tooearly.alarm.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tooearly.alarm.alarm.AlarmScheduler
import com.tooearly.alarm.data.AlarmModel
import com.tooearly.alarm.data.AlarmRepository
import com.tooearly.alarm.data.SettingsStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUi(
    val alarms: List<AlarmModel> = emptyList(),
    val storySeen: Boolean = true,
    val loaded: Boolean = false
)

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val ctx = app.applicationContext
    private val repo = AlarmRepository(ctx)

    val ui: StateFlow<HomeUi> =
        combine(repo.alarms, SettingsStore.storySeen(ctx)) { a, s -> HomeUi(a, s, true) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUi())

    /** id == 0 means a new alarm. */
    fun save(a: AlarmModel) = viewModelScope.launch {
        val x = if (a.id == 0) a.copy(id = repo.nextId()) else a
        repo.upsert(x)
        AlarmScheduler.schedule(ctx, x)
    }

    fun toggle(a: AlarmModel) = save(a.copy(enabled = !a.enabled))

    fun delete(a: AlarmModel) = viewModelScope.launch {
        AlarmScheduler.cancel(ctx, a.id)
        repo.delete(a.id)
    }

    fun test(a: AlarmModel) = AlarmScheduler.scheduleTest(ctx, a)

    fun markStorySeen() = viewModelScope.launch { SettingsStore.setStorySeen(ctx) }
}
