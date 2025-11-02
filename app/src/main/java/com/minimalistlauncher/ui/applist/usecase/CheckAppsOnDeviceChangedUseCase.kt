package com.minimalistlauncher.ui.applist.usecase

import com.minimalistlauncher.data.applist.AndroidAppRepository
import javax.inject.Inject

/*
* Note: tried to use ACTION_PACKAGE_REMOVED / ACTION_PACKAGE_ADDED intents for
* broadcast receivers, but neither actions were broadcasted
* (looks like newer Android versions stopped supporting these actions??)
* */
class CheckAppsOnDeviceChangedUseCase @Inject constructor(
    private val androidAppRepository: AndroidAppRepository
) {
    suspend fun execute(): Boolean {
        return androidAppRepository.hasAppsOnDeviceChanged().also {
            androidAppRepository.storeAppsOnDeviceState()
        }
    }
}