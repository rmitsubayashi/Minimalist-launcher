package com.minimalistlauncher.ui.applist.usecase

import com.minimalistlauncher.data.applist.HiddenAppRepository
import com.minimalistlauncher.ui.applist.AppListApp
import javax.inject.Inject

class HideAppUseCase @Inject constructor(
    private val hiddenAppRepository: HiddenAppRepository,
    private val getDefaultAppLabelUseCase: GetDefaultAppLabelUseCase
) {
    fun execute(app: AppListApp) {
        val defaultAppLabel = getDefaultAppLabelUseCase.execute(app.packageName) ?: app.label
        hiddenAppRepository.addHiddenApp(defaultAppLabel, app.packageName)
    }
}