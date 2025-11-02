package com.minimalistlauncher.ui.settings

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.minimalistlauncher.data.applist.AppListRepository
import com.minimalistlauncher.ui.applist.AppListApp
import com.minimalistlauncher.ui.settings.component.AddAppListItemScreenArgs
import com.minimalistlauncher.ui.settings.usecase.AddAppUseCase
import com.minimalistlauncher.ui.settings.usecase.AddFolderUseCase
import com.minimalistlauncher.ui.settings.usecase.GetAddableAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddAppListItemViewModel @Inject constructor(
    private val getAddableAppsUseCase: GetAddableAppsUseCase,
    private val addFolderUseCase: AddFolderUseCase,
    private val addAppUseCase: AddAppUseCase,
    private val state: SavedStateHandle
) : ViewModel() {
    val appList: StateFlow<List<AppListApp>> = state.getStateFlow(
        key = APP_LIST_STATE_KEY, initialValue = emptyList()
    )
    val snackBarText: StateFlow<String?> = state.getStateFlow(
        key = SNACK_BAR_STATE_KEY, initialValue = null
    )
    val successfullyAddedItem: StateFlow<Boolean?> = state.getStateFlow(
        key = SUCCESSFULLY_ADDED_ITEM_KEY, initialValue = null
    )

    init {
        viewModelScope.launch {
            state[APP_LIST_STATE_KEY] = getAddableAppsUseCase.execute(
                state.toRoute<AddAppListItemScreenArgs>().folderID
            )
        }
    }

    fun addFolder(folderName: String) {
        viewModelScope.launch {
            try {
                addFolderUseCase.execute(state.toRoute<AddAppListItemScreenArgs>().folderID, folderName)
                state[SUCCESSFULLY_ADDED_ITEM_KEY] = true
                state[SNACK_BAR_STATE_KEY] = "Successfully added folder"
            } catch (e: Exception) {
                if (e is AppListRepository.FolderExistsException) {
                    state[SNACK_BAR_STATE_KEY] = "Folder already exists"
                } else {
                    state[SNACK_BAR_STATE_KEY] = "Error"
                }
            }

        }
    }

    fun addApp(app: AppListApp?) {
        viewModelScope.launch {
            if (app == null) {
                state[SNACK_BAR_STATE_KEY] = "App not selected"
                return@launch
            }

            try {
                addAppUseCase.execute(state.toRoute<AddAppListItemScreenArgs>().folderID, app)
                state[APP_LIST_STATE_KEY] = getAddableAppsUseCase.execute(
                    state.toRoute<AddAppListItemScreenArgs>().folderID
                )
                state[SUCCESSFULLY_ADDED_ITEM_KEY] = true
                state[SNACK_BAR_STATE_KEY] = "Successfully added app"
            } catch (e: Exception) {
                if (e is AppListRepository.AppExistsException) {
                    state[SNACK_BAR_STATE_KEY] = "App exists already"
                } else {
                    state[SNACK_BAR_STATE_KEY] = "Error"
                }
            }
        }
    }

    fun clearSnackBarEvent() {
        state[SNACK_BAR_STATE_KEY] = null
    }

    fun clearSuccessfullyAddedItemEvent() {
        state[SUCCESSFULLY_ADDED_ITEM_KEY] = null
    }
}

private const val APP_LIST_STATE_KEY = "app_list"
private const val SNACK_BAR_STATE_KEY = "snack_bar"
private const val SUCCESSFULLY_ADDED_ITEM_KEY = "successfully_added_item"