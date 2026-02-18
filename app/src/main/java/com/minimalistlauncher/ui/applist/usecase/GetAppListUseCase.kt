package com.minimalistlauncher.ui.applist.usecase

import android.content.Context
import com.minimalistlauncher.R
import com.minimalistlauncher.data.applist.AndroidAppRepository
import com.minimalistlauncher.data.applist.AppListRepository
import com.minimalistlauncher.data.applist.HiddenAppRepository
import com.minimalistlauncher.ui.applist.AppListApp
import com.minimalistlauncher.ui.applist.AppListFolder
import com.minimalistlauncher.ui.applist.AppListItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject


class GetAppListUseCase @Inject constructor(
    private val appListRepository: AppListRepository,
    private val hiddenAppRepository: HiddenAppRepository,
    private val androidAppRepository: AndroidAppRepository,
    @ApplicationContext
    private val context: Context
) {
    suspend fun execute(): List<AppListItem> {
        val appsOnDevice = androidAppRepository.getAppsOnDevice()
        val appList = appListRepository.getFoldersAndApps()
        val removedUninstalledApps = removeUninstalledApps(appList, appsOnDevice.map { it.packageName }.toSet())
        val addedOtherApps = addOtherApps(appsOnDevice, removedUninstalledApps)
        val hiddenAppPackageIDs = hiddenAppRepository.getHiddenApps().first().map { it.packageName }
        val removedHiddenApps = removeHiddenApps(addedOtherApps, hiddenAppPackageIDs.toSet())

        return reorderAppList(removedHiddenApps)
    }

    private suspend fun removeUninstalledApps(appList: List<AppListItem>, appsOnDevice: Set<String>): List<AppListItem> {
        return appList.mapNotNull { appListItem ->
            when (appListItem) {
                is AppListFolder -> appListItem.copy(content = removeUninstalledApps(appListItem.content, appsOnDevice))
                is AppListApp -> {
                    if (appsOnDevice.contains(appListItem.packageName)) {
                        appListItem.copy()
                    } else {
                        appListRepository.remove(appListItem.databaseID)
                        null
                    }
                }
                else -> throw TypeCastException()
            }
        }
    }

    private fun reorderAppList(appList: List<AppListItem>): List<AppListItem> {
        val unorderedList = appList.map { appListItem ->
            when (appListItem) {
                is AppListFolder -> {
                    AppListFolder(appListItem.databaseID, appListItem.label, reorderAppList(appListItem.content))
                }
                is AppListApp -> appListItem.copy()
                else -> throw TypeCastException()
            }
        }

        return unorderedList.sortedBy { item ->
            val otherText = context.getText(R.string.app_list_other).toString()
            if (item is AppListFolder && item.label == otherText && item.databaseID == AppListItem.NOT_IN_DATABASE_ID) {
                "zzzzzz"
            } else {
                when (item) {
                    is AppListFolder -> item.label.lowercase()
                    is AppListApp -> item.label.lowercase()
                    else -> throw TypeCastException()
                }
            }
        }
    }

    private fun addOtherApps(appsOnDevice: List<AppListApp>, appList: List<AppListItem>): List<AppListItem> {
        val otherText = context.getText(R.string.app_list_other).toString()
        val otherApps = getOtherApps(appsOnDevice, appList)
        val otherFolder = AppListFolder(AppListItem.NOT_IN_DATABASE_ID, otherText, otherApps)
        return appList.toMutableList().apply {
            add(otherFolder)
        }
    }

    private fun getOtherApps(appsOnDevice: List<AppListApp>, appList: List<AppListItem>): List<AppListApp> {
        val result = appsOnDevice.associateBy { it.packageName }.toMutableMap()
        for (rootNode in appList) {
            findOtherApps(result, rootNode)
        }
        return result.values.toList()
    }

    private fun findOtherApps(result: MutableMap<String, AppListApp>, node: AppListItem) {
        if (node is AppListApp) {
            result.remove(node.packageName)
            return
        }
        if (node is AppListFolder) {
            for (nextNode in node.content) {
                findOtherApps(result, nextNode)
            }
        }
    }

    private fun removeHiddenApps(appList: List<AppListItem>, hiddenAppPackageIDs: Set<String>): List<AppListItem> {
        return appList.mapNotNull { appListItem ->
            when (appListItem) {
                is AppListApp -> if (hiddenAppPackageIDs.contains(appListItem.packageName)) null else appListItem
                is AppListFolder -> appListItem.copy(content = removeHiddenApps(appListItem.content, hiddenAppPackageIDs))
                else -> throw TypeCastException()
            }
        }
    }
}