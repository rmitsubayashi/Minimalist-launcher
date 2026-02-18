package com.minimalistlauncher.ui.settings.usecase

import com.minimalistlauncher.data.applist.AndroidAppRepository
import com.minimalistlauncher.data.applist.AppListRepository
import com.minimalistlauncher.data.applist.HiddenAppRepository
import com.minimalistlauncher.ui.applist.AppListApp
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class GetAddableAppsUseCase @Inject constructor(
    private val appListRepository: AppListRepository,
    private val hiddenAppsRepository: HiddenAppRepository,
    private val androidAppRepository: AndroidAppRepository
) {
    suspend fun execute(folderID: Long): List<AppListApp> {
        // we only check the current folder for duplicate apps, not the entire folder hierarchy.
        // the user can add apps in multiple folders
        val folderContents = if (folderID == GetAddableFoldersUseCase.ROOT_FOLDER_ID) {
            appListRepository.getFoldersAndApps()
        } else {
            appListRepository.getFolder(folderID)?.content ?: return emptyList()
        }
        val availableApps = androidAppRepository.getAppsOnDevice().toMutableList()
        for (item in folderContents) {
            if (item is AppListApp) {
                availableApps.removeAll { it.packageName == item.packageName }
            }
        }
        val hiddenAppPackageIDs = hiddenAppsRepository.getHiddenApps().first().map { it.packageName }.toSet()
        availableApps.removeAll { hiddenAppPackageIDs.contains(it.packageName) }

        return availableApps.sortedBy { it.label }
    }
}