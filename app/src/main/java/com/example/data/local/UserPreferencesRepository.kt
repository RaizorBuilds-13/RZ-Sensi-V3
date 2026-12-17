package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rz_sensi_prefs")

data class UserPreferencesState(
    val onboardingCompleted: Boolean = false,
    val darkThemeEnabled: Boolean = true,
    val selectedDeviceId: String? = null,
    val customUserDpi: Int? = null,
    val activeVersionId: String = "ob56",
    val playstyleName: String = "DRAG_HEADSHOT",
    val gripName: String = "TWO_THUMB",
    val boosterChecklistMask: Int = 0
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val SELECTED_DEVICE_ID = stringPreferencesKey("selected_device_id")
        val CUSTOM_DPI = intPreferencesKey("custom_dpi")
        val ACTIVE_VERSION_ID = stringPreferencesKey("active_version_id")
        val PLAYSTYLE = stringPreferencesKey("playstyle")
        val GRIP = stringPreferencesKey("grip")
        val BOOSTER_MASK = intPreferencesKey("booster_mask")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
        UserPreferencesState(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            darkThemeEnabled = prefs[Keys.DARK_THEME] ?: true,
            selectedDeviceId = prefs[Keys.SELECTED_DEVICE_ID],
            customUserDpi = prefs[Keys.CUSTOM_DPI],
            activeVersionId = prefs[Keys.ACTIVE_VERSION_ID] ?: "ob56",
            playstyleName = prefs[Keys.PLAYSTYLE] ?: "DRAG_HEADSHOT",
            gripName = prefs[Keys.GRIP] ?: "TWO_THUMB",
            boosterChecklistMask = prefs[Keys.BOOSTER_MASK] ?: 0
        )
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setDarkThemeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setSelectedDevice(deviceId: String, defaultDpi: Int? = null) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_DEVICE_ID] = deviceId
            if (defaultDpi != null) {
                prefs[Keys.CUSTOM_DPI] = defaultDpi
            }
        }
    }

    suspend fun setCustomUserDpi(dpi: Int) {
        context.dataStore.edit { it[Keys.CUSTOM_DPI] = dpi.coerceIn(280, 1200) }
    }

    suspend fun setActiveVersionId(versionId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_VERSION_ID] = versionId }
    }

    suspend fun setPlaystyle(playstyleName: String) {
        context.dataStore.edit { it[Keys.PLAYSTYLE] = playstyleName }
    }

    suspend fun setGrip(gripName: String) {
        context.dataStore.edit { it[Keys.GRIP] = gripName }
    }

    suspend fun toggleBoosterChecklistBit(bitIndex: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOSTER_MASK] ?: 0
            prefs[Keys.BOOSTER_MASK] = current xor (1 shl bitIndex)
        }
    }

    suspend fun resetAllPreferences() {
        context.dataStore.edit { it.clear() }
    }
}
