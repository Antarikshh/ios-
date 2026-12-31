package com.glasslauncher.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.io.IOException

private val Context.layoutDataStore by preferencesDataStore(name = "home_layout")

class LayoutStore(private val context: Context) {

    private val dockKey = stringPreferencesKey("dock")
    private val gridKey = stringPreferencesKey("grid")

    suspend fun load(): HomeLayout? {
        val prefs = context.layoutDataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .first()
        val dock = prefs[dockKey] ?: return null
        return HomeLayout(dock.toKeys(), prefs[gridKey].orEmpty().toKeys())
    }

    suspend fun save(layout: HomeLayout) {
        try {
            context.layoutDataStore.edit {
                it[dockKey] = layout.dock.joinToString("\n")
                it[gridKey] = layout.grid.joinToString("\n")
            }
        } catch (e: IOException) {
            android.util.Log.w("LayoutStore", "Could not save layout", e)
        }
    }

    private fun String.toKeys() = split('\n').filter { it.isNotBlank() }
}
