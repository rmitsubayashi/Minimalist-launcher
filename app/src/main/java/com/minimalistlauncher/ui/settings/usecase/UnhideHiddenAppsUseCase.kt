package com.minimalistlauncher.ui.settings.usecase

import com.minimalistlauncher.data.applist.HiddenAppRepository
import com.minimalistlauncher.ui.applist.HiddenApp
import javax.inject.Inject

class UnhideHiddenAppsUseCase @Inject constructor(
    private val hiddenAppRepository: HiddenAppRepository
) {

    fun execute(apps: List<HiddenApp>) {
        for (app in apps) {
            hiddenAppRepository.removeHiddenApp(app)
        }
    }
}