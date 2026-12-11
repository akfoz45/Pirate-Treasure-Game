package com.korsanhazinesi.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.korsanhazinesi.domain.model.OpponentMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "korsan_hazinesi_progress"
)

class ProgressRepository(private val context: Context) {

    private val completedKeysPref = stringSetPreferencesKey("completed_levels")

    val completedLevelKeys: Flow<Set<String>> = context.progressDataStore.data
        .map { prefs -> prefs[completedKeysPref] ?: emptySet() }

    suspend fun markLevelCompleted(level: Int, mode: OpponentMode) {
        val key = progressKey(level, mode)
        context.progressDataStore.edit { prefs ->
            val current = prefs[completedKeysPref] ?: emptySet()
            prefs[completedKeysPref] = current + key
        }
    }

    companion object {
        fun progressKey(level: Int, mode: OpponentMode): String = "${level}_${mode.name}"
    }
}