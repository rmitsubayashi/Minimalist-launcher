package com.minimalistlauncher.ui.settings.usecase

import com.minimalistlauncher.data.applist.HiddenAppRepository
import com.minimalistlauncher.ui.applist.HiddenApp
import javax.inject.Inject

class GetHiddenAppsUseCase @Inject constructor(
    private val hiddenAppRepository: HiddenAppRepository
) {

    suspend fun execute(): List<HiddenApp> {
        return hiddenAppRepository.getHiddenApps()
    }
}