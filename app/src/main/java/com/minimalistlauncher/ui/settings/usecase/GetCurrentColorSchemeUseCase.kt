package com.minimalistlauncher.ui.settings.usecase

import com.minimalistlauncher.data.settings.SettingsRepository
import com.minimalistlauncher.ui.theme.CustomColorScheme
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCurrentColorSchemeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    suspend fun execute(): Flow<CustomColorScheme> {
        return settingsRepository.getCustomColorScheme()
    }
}