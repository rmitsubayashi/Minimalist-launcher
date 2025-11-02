package com.minimalistlauncher.ui.settings.usecase

import com.minimalistlauncher.data.settings.SettingsRepository
import com.minimalistlauncher.ui.theme.CustomColorScheme
import javax.inject.Inject

class SetColorSchemeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    fun execute(colorScheme: CustomColorScheme) {
        settingsRepository.setCustomColorScheme(colorScheme)
    }
}