package com.minimalistlauncher.ui.settings.usecase

import com.minimalistlauncher.data.applist.AppListRepository
import javax.inject.Inject

class AddFolderUseCase @Inject constructor(
    private val appListRepository: AppListRepository
) {
    suspend fun execute(
        parentFolderID: Long?,
        folderName: String
    ) {
        val databaseID = if (parentFolderID == GetAddableFoldersUseCase.ROOT_FOLDER_ID) null else parentFolderID
        appListRepository.addFolder(databaseID, folderName)
    }
}