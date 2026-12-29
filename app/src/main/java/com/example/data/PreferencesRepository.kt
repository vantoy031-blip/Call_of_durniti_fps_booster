package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.optimizerDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "cod_fps_optimizer_prefs"
)

data class UserPreferences(
  val language: AppLanguage = AppLanguage.ENGLISH,
  val preferredRefreshHz: Int = 0, // 0 = System Auto
  val pollingIntervalMs: Long = 1500L,
  val completedChecklistKeys: Set<String> = emptySet(),
  val lastGameLaunchMillis: Long = 0L,
  val probeEnabled: Boolean = true,
)

class PreferencesRepository(private val context: Context) {

  private object Keys {
    val LANGUAGE_CODE = stringPreferencesKey("language_code")
    val PREFERRED_REFRESH_HZ = intPreferencesKey("preferred_refresh_hz")
    val POLLING_INTERVAL_MS = longPreferencesKey("polling_interval_ms")
    val COMPLETED_CHECKLIST = stringSetPreferencesKey("completed_checklist")
    val LAST_GAME_LAUNCH = longPreferencesKey("last_game_launch")
    val PROBE_ENABLED = booleanPreferencesKey("probe_enabled")
  }

  val preferencesFlow: Flow<UserPreferences> = context.optimizerDataStore.data
    .catch { exception ->
      if (exception is IOException) {
        emit(emptyPreferences())
      } else {
        throw exception
      }
    }
    .map { prefs ->
      UserPreferences(
        language = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE]),
        preferredRefreshHz = prefs[Keys.PREFERRED_REFRESH_HZ] ?: 0,
        pollingIntervalMs = (prefs[Keys.POLLING_INTERVAL_MS] ?: 1500L).coerceIn(1000L, 5000L),
        completedChecklistKeys = prefs[Keys.COMPLETED_CHECKLIST] ?: emptySet(),
        lastGameLaunchMillis = prefs[Keys.LAST_GAME_LAUNCH] ?: 0L,
        probeEnabled = prefs[Keys.PROBE_ENABLED] ?: true,
      )
    }

  suspend fun setLanguage(language: AppLanguage) {
    context.optimizerDataStore.edit { it[Keys.LANGUAGE_CODE] = language.code }
  }

  suspend fun setPreferredRefreshHz(hz: Int) {
    context.optimizerDataStore.edit { it[Keys.PREFERRED_REFRESH_HZ] = hz }
  }

  suspend fun setPollingIntervalMs(intervalMs: Long) {
    context.optimizerDataStore.edit { it[Keys.POLLING_INTERVAL_MS] = intervalMs }
  }

  suspend fun toggleChecklistKey(key: String) {
    context.optimizerDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_CHECKLIST] ?: emptySet()
      prefs[Keys.COMPLETED_CHECKLIST] = if (key in current) current - key else current + key
    }
  }

  suspend fun recordGameLaunch(timestampMillis: Long = System.currentTimeMillis()) {
    context.optimizerDataStore.edit { it[Keys.LAST_GAME_LAUNCH] = timestampMillis }
  }

  suspend fun setProbeEnabled(enabled: Boolean) {
    context.optimizerDataStore.edit { it[Keys.PROBE_ENABLED] = enabled }
  }

  suspend fun resetPreferences() {
    context.optimizerDataStore.edit { prefs ->
      prefs[Keys.PREFERRED_REFRESH_HZ] = 0
      prefs[Keys.POLLING_INTERVAL_MS] = 1500L
      prefs[Keys.PROBE_ENABLED] = true
    }
  }
}
