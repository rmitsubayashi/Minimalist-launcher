package com.minimalistlauncher.ui.applist.usecase

import com.minimalistlauncher.data.applist.AndroidAppRepository
import com.minimalistlauncher.ui.applist.AppListApp
import com.minimalistlauncher.ui.applist.AppShortcut
import javax.inject.Inject

class GetAppShortcutsUseCase @Inject constructor(
    private val androidAppRepository: AndroidAppRepository
) {
    fun execute(app: AppListApp): List<AppShortcut> {
        return androidAppRepository.getAppShortcuts(app)
    }
}