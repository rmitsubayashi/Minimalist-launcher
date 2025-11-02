package com.minimalistlauncher.data.applist

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Process
import com.minimalistlauncher.data.SharedPreferences
import com.minimalistlauncher.ui.applist.AppListApp
import com.minimalistlauncher.ui.applist.AppListItem
import com.minimalistlauncher.ui.applist.AppShortcut
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AndroidAppRepository @Inject constructor(
    private val sharedPreferences: SharedPreferences,
    @ApplicationContext
    private val context: Context
) {
    fun getAppsOnDevice(): List<AppListApp> {
        val currentProfile = Process.myUserHandle()
        val launcherAppsService = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        val activityList = launcherAppsService.getActivityList(null, currentProfile)
        return activityList.map { activity ->
            AppListApp(AppListItem.NOT_IN_DATABASE_ID, activity.label.toString(), activity.applicationInfo.packageName)
        }
    }

    fun getAppShortcuts(app: AppListApp): List<AppShortcut> {
        val shortcutQuery = LauncherApps.ShortcutQuery()
        // excluding pinned shortcuts for now
        shortcutQuery.setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST)
        shortcutQuery.setPackage(app.packageName)

        val launcherService = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        return try {
            launcherService.getShortcuts(shortcutQuery, Process.myUserHandle())?.map { shortcutInfo ->
                AppShortcut(shortcutInfo.id, shortcutInfo.`package`, shortcutInfo.shortLabel.toString())
            } ?: emptyList()
        } catch (e: SecurityException) {
            // happens when the app is not the default launcher
            emptyList()
        }
    }

    suspend fun storeAppsOnDeviceState() {
        val apps = getAppsOnDevice()
        sharedPreferences.putAppsOnDeviceSnapshot(
            createAppsOnDeviceHash(apps)
        )
    }

    suspend fun hasAppsOnDeviceChanged(): Boolean {
        val apps = getAppsOnDevice()
        val currentHash = createAppsOnDeviceHash(apps)
        val previousHash = sharedPreferences.getAppsOnDeviceSnapshot().first()
        // if first request, we consider this not changed
        if (previousHash == null) { return false }
        return previousHash != currentHash
    }

    private fun createAppsOnDeviceHash(apps: List<AppListApp>): String {
        val beforeHash = apps.sortedBy { it.packageName }.joinToString(" ") { it.packageName }
        return beforeHash.hashCode().toString()
    }
}