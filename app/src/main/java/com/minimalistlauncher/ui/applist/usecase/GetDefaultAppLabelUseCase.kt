package com.minimalistlauncher.ui.applist.usecase

import com.minimalistlauncher.data.applist.AndroidAppRepository
import javax.inject.Inject

class GetDefaultAppLabelUseCase @Inject constructor(
    private val androidAppRepository: AndroidAppRepository
) {
    fun execute(appPackageName: String): String? {
        val apps = androidAppRepository.getAppsOnDevice()
        return apps.firstOrNull {
            it.packageName == appPackageName
        }?.label
    }
}