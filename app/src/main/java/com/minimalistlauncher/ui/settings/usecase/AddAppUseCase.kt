package com.minimalistlauncher.ui.settings.usecase

import com.minimalistlauncher.data.applist.AppListRepository
import com.minimalistlauncher.ui.applist.AppListApp
import javax.inject.Inject

class AddAppUseCase @Inject constructor(
    private val appListRepository: AppListRepository
) {
    suspend fun execute(parentFolderID: Long?, app: AppListApp) {
        val databaseID = if (parentFolderID == GetAddableFoldersUseCase.ROOT_FOLDER_ID) null else parentFolderID
        appListRepository.addApp(databaseID, app.packageName, app.label)
    }
}