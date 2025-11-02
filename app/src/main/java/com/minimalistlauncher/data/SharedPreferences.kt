package com.minimalistlauncher.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.minimalistlauncher.ui.theme.CustomColorScheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SharedPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    fun getAppsOnDeviceSnapshot(): Flow<String?> {
        val key = stringPreferencesKey(KEY_APPS_ON_DEVICE_SNAPSHOT)
        return dataStore.data.map { preferences -> preferences[key] }
    }

    suspend fun putAppsOnDeviceSnapshot(snapshotHash: String) {
        dataStore.edit { currentSettings ->
            val key = stringPreferencesKey(KEY_APPS_ON_DEVICE_SNAPSHOT)
            currentSettings[key] = snapshotHash
        }
    }

    // no dark mode
    fun getCustomColorScheme(): Flow<CustomColorScheme?> {
        val key = intPreferencesKey(KEY_CUSTOM_COLOR_SCHEME)
        val dbIDFlow = dataStore.data.map { preferences -> preferences[key] }
        return dbIDFlow.map { dbID -> CustomColorScheme.entries.firstOrNull { entry -> entry.dbID == dbID } }.distinctUntilChanged()
    }

    // includes dark mode
    fun getPreviouslyShownColorScheme(): Flow<CustomColorScheme?> {
        val key = intPreferencesKey(KEY_PREVIOUS_COLOR_SCHEME)
        val dbIDFlow = dataStore.data.map { preferences -> preferences[key] }
        return dbIDFlow.map { dbID -> CustomColorScheme.entries.firstOrNull { entry -> entry.dbID == dbID } }.distinctUntilChanged()
    }

    suspend fun putCustomColorScheme(scheme: CustomColorScheme) {
        dataStore.edit { currentSettings ->
            val key = intPreferencesKey(KEY_CUSTOM_COLOR_SCHEME)
            currentSettings[key] = scheme.dbID
        }
    }

    suspend fun putPreviouslyShownColorScheme(scheme: CustomColorScheme) {
        dataStore.edit { currentSettings ->
            val key = intPreferencesKey(KEY_PREVIOUS_COLOR_SCHEME)
            currentSettings[key] = scheme.dbID
        }
    }

    companion object {
        private const val KEY_APPS_ON_DEVICE_SNAPSHOT = "apps_on_device"
        private const val KEY_CUSTOM_COLOR_SCHEME = "custom_color_scheme"
        private const val KEY_PREVIOUS_COLOR_SCHEME = "previous_color_scheme"
    }

}