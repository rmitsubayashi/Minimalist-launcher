package com.minimalistlauncher.ui.applist.usecase

import com.minimalistlauncher.data.applist.AppListRepository
import com.minimalistlauncher.ui.applist.AppListApp
import com.minimalistlauncher.ui.applist.AppListFolder
import com.minimalistlauncher.ui.applist.AppListItem
import javax.inject.Inject

class ChangeAppListItemLabelUseCase @Inject constructor(
    private val appListRepository: AppListRepository
) {
    suspend fun execute(item: AppListItem, newLabel: String) {
        if (item is AppListApp) {
            appListRepository.changeAppLabel(item.databaseID, newLabel)
        } else if (item is AppListFolder) {
            appListRepository.changeFolderName(item.databaseID, newLabel)
        }
    }
}