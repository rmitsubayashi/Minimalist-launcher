package com.minimalistlauncher.ui

import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimalistlauncher.data.settings.SettingsRepository
import com.minimalistlauncher.ui.theme.CustomColorScheme
import com.minimalistlauncher.ui.theme.mapCustomColorSchemeToColors
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val state: SavedStateHandle
) : ViewModel() {

    val colorSchemeState: StateFlow<CustomColorScheme?> = state.getStateFlow(
        key = COLOR_SCHEME_STATE_KEY, initialValue = null
    )

    val updateWallpaperState: StateFlow<Int?> = state.getStateFlow(
        key = UPDATE_WALLPAPER_KEY, initialValue = null
    )
    private var isDarkMode: Boolean? = null

    fun clearUpdateWallpaperState() {
        state[UPDATE_WALLPAPER_KEY] = null
    }

    fun updateDarkMode(newDarkMode: Boolean) {
        if (isDarkMode != newDarkMode) {
            loadColorScheme(newDarkMode)
            isDarkMode = newDarkMode
        }
    }

    private fun loadColorScheme(darkMode: Boolean) {

        viewModelScope.launch {
            settingsRepository.getCustomColorScheme().collect {
                val actualColorScheme = when  {
                    it == CustomColorScheme.NATURAL && !darkMode -> CustomColorScheme.NATURAL
                    it == CustomColorScheme.NATURAL && darkMode -> CustomColorScheme.NATURAL_DARK
                    it == CustomColorScheme.BUBBLEGUM && !darkMode -> CustomColorScheme.BUBBLEGUM
                    it == CustomColorScheme.BUBBLEGUM && darkMode -> CustomColorScheme.BUBBLEGUM_DARK
                    it == CustomColorScheme.EARTHY && !darkMode -> CustomColorScheme.EARTHY
                    it == CustomColorScheme.EARTHY && darkMode -> CustomColorScheme.EARTHY_DARK
                    it == CustomColorScheme.NEWSPAPER && !darkMode -> CustomColorScheme.NEWSPAPER
                    it == CustomColorScheme.NEWSPAPER && darkMode -> CustomColorScheme.NEWSPAPER_DARK
                    darkMode -> CustomColorScheme.DEFAULT_DARK
                    else -> CustomColorScheme.DEFAULT
                }

                state[COLOR_SCHEME_STATE_KEY] = actualColorScheme

                val previousColorScheme = settingsRepository.getPreviouslyShownColorScheme().first()
                if (previousColorScheme != actualColorScheme) {
                    // when user pops the launcher screen to view recent apps, the original wallpaper appears.
                    // to make the UI feel natural, change the wallpaper to be the background color
                    val colorSchemeColors = mapCustomColorSchemeToColors(actualColorScheme)
                    state[UPDATE_WALLPAPER_KEY] = colorSchemeColors.surface.toArgb()

                    settingsRepository.setCurrentlyShownColorScheme(actualColorScheme)
                }

            }
        }
    }

}

private const val COLOR_SCHEME_STATE_KEY = "color_scheme"
private const val UPDATE_WALLPAPER_KEY = "update_wallpaper"