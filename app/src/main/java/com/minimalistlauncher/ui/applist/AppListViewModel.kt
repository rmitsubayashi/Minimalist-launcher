package com.minimalistlauncher.ui.applist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimalistlauncher.ui.applist.usecase.ChangeAppListItemLabelUseCase
import com.minimalistlauncher.ui.applist.usecase.CheckAppsOnDeviceChangedUseCase
import com.minimalistlauncher.ui.applist.usecase.DeleteAppListItemUseCase
import com.minimalistlauncher.ui.applist.usecase.GetAppListUseCase
import com.minimalistlauncher.ui.applist.usecase.GetAppShortcutsUseCase
import com.minimalistlauncher.ui.applist.usecase.GetDefaultAppLabelUseCase
import com.minimalistlauncher.ui.applist.usecase.HideAppUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppListViewModel @Inject constructor(
    private val getAppListUseCase: GetAppListUseCase,
    private val deleteAppListItemUseCase: DeleteAppListItemUseCase,
    private val getAppShortcutsUseCase: GetAppShortcutsUseCase,
    private val changeAppListItemLabelUseCase: ChangeAppListItemLabelUseCase,
    private val getDefaultAppLabelUseCase: GetDefaultAppLabelUseCase,
    private val checkAppsOnDeviceChangedUseCase: CheckAppsOnDeviceChangedUseCase,
    private val hideAppUseCase: HideAppUseCase,
    private val state: SavedStateHandle
) : ViewModel() {
    val appList: StateFlow<List<AppListItem>> = state.getStateFlow(
        key = APP_LIST_STATE_KEY, initialValue = emptyList()
    )

    fun fetchAppList() {
        viewModelScope.launch {
            getAppList()
        }
    }

    // not uninstall, just from home screen display
    fun deleteAppListItem(item: AppListItem) {
        viewModelScope.launch {
            deleteAppListItemUseCase.execute(item)

            fetchAppList()
        }
    }

    fun getAppShortcuts(app: AppListApp): List<AppShortcut> {
        return getAppShortcutsUseCase.execute(app)
    }

    fun getDefaultAppLabel(appListApp: AppListApp): String? {
        return getDefaultAppLabelUseCase.execute(appListApp.packageName)
    }

    fun changeAppListItemLabel(appListItem: AppListItem, newLabel: String) {
        viewModelScope.launch {
            changeAppListItemLabelUseCase.execute(appListItem, newLabel)

            fetchAppList()
        }
    }

    fun checkForAppInstallsAndUninstalls() {
        viewModelScope.launch {
            val changed = checkAppsOnDeviceChangedUseCase.execute()
            if (changed) {
                fetchAppList()
            }
        }
    }

    fun hideApp(app: AppListApp) {
        viewModelScope.launch {
            hideAppUseCase.execute(app)
            getAppList()
        }
    }

    private suspend fun getAppList() {
        state[APP_LIST_STATE_KEY] = getAppListUseCase.execute()
    }


}

private const val APP_LIST_STATE_KEY = "app_list"