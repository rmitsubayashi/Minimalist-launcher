package com.minimalistlauncher.ui.settings.usecase

import com.minimalistlauncher.data.applist.AppListRepository
import com.minimalistlauncher.ui.applist.AppListFolder
import com.minimalistlauncher.ui.applist.AppListItem
import javax.inject.Inject

class GetAddableFoldersUseCase @Inject constructor(
    private val appListRepository: AppListRepository
){
    suspend fun execute(): List<AppListItem> {
        val folders = appListRepository.getFolders()
        val rootFolder = AppListFolder(ROOT_FOLDER_ID, "root", folders)
        return listOf(rootFolder)
    }

    companion object {
        const val ROOT_FOLDER_ID = -2L
    }
}