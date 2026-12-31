package com.glasslauncher

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.glasslauncher.data.AppInfo
import com.glasslauncher.data.AppRepository
import com.glasslauncher.data.HomeLayout
import com.glasslauncher.data.LayoutStore
import com.glasslauncher.data.Slot
import com.glasslauncher.data.move
import com.glasslauncher.data.reconcile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeState(
    val all: List<AppInfo> = emptyList(),
    val dock: List<AppInfo> = emptyList(),
    val grid: List<AppInfo> = emptyList(),
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)
    private val store = LayoutStore(application)
    private var layout: HomeLayout? = null
    private var appsByKey: Map<String, AppInfo> = emptyMap()

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _homeSignal = MutableStateFlow(0)
    val homeSignal: StateFlow<Int> = _homeSignal.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = store.load()
            repository.observeApps().collect { apps ->
                if (apps.isEmpty()) return@collect
                appsByKey = apps.associateBy { it.key }
                val next = reconcile(layout ?: saved, apps.map { it.key }, repository.defaultDockKeys(apps))
                layout = next
                publish(apps, next)
                store.save(next)
            }
        }
    }

    fun onHomePressed() = _homeSignal.update { it + 1 }

    /** Moves an icon and returns the slot it ended up in. */
    fun moveIcon(from: Slot, to: Slot): Slot {
        val current = layout ?: return from
        val (next, landed) = current.move(from, to)
        if (next != current) {
            layout = next
            publish(_state.value.all, next)
        }
        return landed
    }

    fun saveLayout() {
        val current = layout ?: return
        viewModelScope.launch { store.save(current) }
    }

    private fun publish(all: List<AppInfo>, layout: HomeLayout) {
        _state.value = HomeState(
            all = all,
            dock = layout.dock.mapNotNull { appsByKey[it] },
            grid = layout.grid.mapNotNull { appsByKey[it] },
        )
    }
}
