package com.minimalistlauncher.ui.settings

import androidx.compose.ui.graphics.toColorLong
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimalistlauncher.R
import com.minimalistlauncher.ui.settings.usecase.GetCurrentColorSchemeUseCase
import com.minimalistlauncher.ui.settings.usecase.SetColorSchemeUseCase
import com.minimalistlauncher.ui.theme.BubbleGumColorScheme
import com.minimalistlauncher.ui.theme.CustomColorScheme
import com.minimalistlauncher.ui.theme.EarthyColorScheme
import com.minimalistlauncher.ui.theme.NaturalColorScheme
import com.minimalistlauncher.ui.theme.NewspaperColorScheme
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getCurrentColorSchemeUseCase: GetCurrentColorSchemeUseCase,
    private val setColorSchemeUseCase: SetColorSchemeUseCase,
    private val state: SavedStateHandle
) : ViewModel() {

    val colorScheme: StateFlow<ColorSchemeDisplayObject?> = state.getStateFlow(
        key = COLOR_SCHEME_STATE_KEY, initialValue = null
    )

    val colorSchemeDisplayObjects = listOf(
        ColorSchemeDisplayObject(
            CustomColorScheme.NATURAL,
            R.string.color_scheme_natural,
            NaturalColorScheme.primary.toColorLong(),
            NaturalColorScheme.secondary.toColorLong(),
            NaturalColorScheme.surface.toColorLong(),
            NaturalColorScheme.onSurface.toColorLong()
        ),
        ColorSchemeDisplayObject(
            CustomColorScheme.BUBBLEGUM,
            R.string.color_scheme_bubble_gum,
            BubbleGumColorScheme.primary.toColorLong(),
            BubbleGumColorScheme.secondary.toColorLong(),
            BubbleGumColorScheme.surface.toColorLong(),
            BubbleGumColorScheme.onSurface.toColorLong()
        ),
        ColorSchemeDisplayObject(
            CustomColorScheme.EARTHY,
            R.string.color_scheme_earthy,
            EarthyColorScheme.primary.toColorLong(),
            EarthyColorScheme.secondary.toColorLong(),
            EarthyColorScheme.surface.toColorLong(),
            EarthyColorScheme.onSurface.toColorLong()
        ),
        ColorSchemeDisplayObject(
            CustomColorScheme.NEWSPAPER,
            R.string.color_scheme_newspaper,
            NewspaperColorScheme.primary.toColorLong(),
            NewspaperColorScheme.secondary.toColorLong(),
            NewspaperColorScheme.surface.toColorLong(),
            NewspaperColorScheme.onSurface.toColorLong()
        ),

    )

    private fun mapToColorSchemeDisplayObject(colorScheme: CustomColorScheme): ColorSchemeDisplayObject {
        return colorSchemeDisplayObjects.first { it.colorScheme == colorScheme }
    }

    fun loadSettings() {
        viewModelScope.launch {
            getCurrentColorSchemeUseCase.execute().collect {
                state[COLOR_SCHEME_STATE_KEY] = mapToColorSchemeDisplayObject(it)
            }
        }
    }

    fun setColorScheme(colorScheme: CustomColorScheme) {
        setColorSchemeUseCase.execute(colorScheme)
    }


}

private const val COLOR_SCHEME_STATE_KEY = "color scheme"