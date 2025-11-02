package com.minimalistlauncher.data.settings

import com.minimalistlauncher.data.SharedPreferences
import com.minimalistlauncher.di.IODispatcher
import com.minimalistlauncher.ui.theme.CustomColorScheme
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

class SettingsRepository @Inject constructor(
    private val sharedPreferences: SharedPreferences,
    @IODispatcher
    private val dispatcher: CoroutineDispatcher
) {

    fun setCustomColorScheme(scheme: CustomColorScheme) {
        CoroutineScope(dispatcher).launch {
            sharedPreferences.putCustomColorScheme(scheme)
        }
    }

    fun getCustomColorScheme(): Flow<CustomColorScheme> {
        return sharedPreferences.getCustomColorScheme().map {
            it ?: CustomColorScheme.DEFAULT
        }
    }

    fun getPreviouslyShownColorScheme(): Flow<CustomColorScheme?> {
        return sharedPreferences.getPreviouslyShownColorScheme()
    }

    fun setCurrentlyShownColorScheme(scheme: CustomColorScheme) {
        CoroutineScope(dispatcher).launch {
            sharedPreferences.putPreviouslyShownColorScheme(scheme)
        }
    }
}