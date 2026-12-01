package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "rs_rownok_prefs")

data class TerminalPreferences(
  val activeScriptName: String = BUILTIN_ENGINE_KEY,
  val autoCheckUpdates: Boolean = true,
  val updateManifestUrl: String = "",
  val lastUpdateCheckMillis: Long = 0L,
  val quickPreset: QuickPresetConfig = QuickPresetConfig(),
)

class PreferencesRepository(private val context: Context) {

  private object Keys {
    val ACTIVE_SCRIPT = stringPreferencesKey("active_script_name")
    val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
    val UPDATE_MANIFEST_URL = stringPreferencesKey("update_manifest_url")
    val LAST_UPDATE_CHECK = longPreferencesKey("last_update_check_millis")
    val PRESET_AUTO_FILL = booleanPreferencesKey("preset_auto_fill")
    val PRESET_REGION = stringPreferencesKey("preset_region")
    val PRESET_COUNT = stringPreferencesKey("preset_count")
    val PRESET_THREADS = stringPreferencesKey("preset_threads")
    val PRESET_GUILD_UID = stringPreferencesKey("preset_guild_uid")
  }

  val preferencesFlow: Flow<TerminalPreferences> =
    context.dataStore.data.map { prefs ->
      val storedScript = prefs[Keys.ACTIVE_SCRIPT]
      val normalizedScript =
        if (storedScript.isNullOrBlank() || storedScript.equals("main.py", ignoreCase = true)) {
          BUILTIN_ENGINE_KEY
        } else {
          storedScript
        }
      TerminalPreferences(
        activeScriptName = normalizedScript,
        autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
        updateManifestUrl = prefs[Keys.UPDATE_MANIFEST_URL] ?: "",
        lastUpdateCheckMillis = prefs[Keys.LAST_UPDATE_CHECK] ?: 0L,
        quickPreset =
          QuickPresetConfig(
            autoFillOnStart = prefs[Keys.PRESET_AUTO_FILL] ?: false,
            regionChoice = prefs[Keys.PRESET_REGION] ?: "1",
            accountCount = prefs[Keys.PRESET_COUNT] ?: "4",
            threads = prefs[Keys.PRESET_THREADS] ?: "auto",
            guildUid = prefs[Keys.PRESET_GUILD_UID] ?: "",
          ),
      )
    }

  suspend fun setActiveScriptName(name: String) {
    context.dataStore.edit { it[Keys.ACTIVE_SCRIPT] = name }
  }

  suspend fun setAutoCheckUpdates(enabled: Boolean) {
    context.dataStore.edit { it[Keys.AUTO_CHECK_UPDATES] = enabled }
  }

  suspend fun setUpdateManifestUrl(url: String) {
    context.dataStore.edit { it[Keys.UPDATE_MANIFEST_URL] = url.trim() }
  }

  suspend fun setLastUpdateCheckMillis(millis: Long) {
    context.dataStore.edit { it[Keys.LAST_UPDATE_CHECK] = millis }
  }

  suspend fun saveQuickPreset(config: QuickPresetConfig) {
    context.dataStore.edit {
      it[Keys.PRESET_AUTO_FILL] = config.autoFillOnStart
      it[Keys.PRESET_REGION] = config.regionChoice
      it[Keys.PRESET_COUNT] = config.accountCount
      it[Keys.PRESET_THREADS] = config.threads
      it[Keys.PRESET_GUILD_UID] = config.guildUid
    }
  }
}
