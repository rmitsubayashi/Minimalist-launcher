package com.minimalistlauncher.ui.applist.usecase

import com.minimalistlauncher.data.applist.AppListRepository
import com.minimalistlauncher.ui.applist.AppListApp
import com.minimalistlauncher.ui.applist.AppListFolder
import com.minimalistlauncher.ui.applist.AppListItem
import javax.inject.Inject

class DeleteAppListItemUseCase @Inject constructor(
    private val appListRepository: AppListRepository
) {
    suspend fun execute(item: AppListItem) {
        delete(item)
    }

    private suspend fun delete(item: AppListItem) {
        val databaseID = when (item) {
            is AppListApp -> item.databaseID
            is AppListFolder -> item.databaseID
            else -> return
        }
        appListRepository.remove(databaseID)

        if (item is AppListFolder) {
            for (child in item.content) {
                delete(child)
            }
        }
    }
}