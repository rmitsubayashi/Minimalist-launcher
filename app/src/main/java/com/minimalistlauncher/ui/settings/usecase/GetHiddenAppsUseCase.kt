package com.minimalistlauncher.ui.settings.usecase

import com.minimalistlauncher.data.applist.HiddenAppRepository
import com.minimalistlauncher.ui.applist.HiddenApp
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHiddenAppsUseCase @Inject constructor(
    private val hiddenAppRepository: HiddenAppRepository
) {

    fun execute(): Flow<List<HiddenApp>> {
        return hiddenAppRepository.getHiddenApps()
    }
}