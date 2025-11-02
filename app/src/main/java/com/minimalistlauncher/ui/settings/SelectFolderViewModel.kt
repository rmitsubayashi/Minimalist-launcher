package com.minimalistlauncher.ui.settings

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimalistlauncher.ui.applist.AppListFolder
import com.minimalistlauncher.ui.applist.AppListItem
import com.minimalistlauncher.ui.settings.usecase.GetAddableFoldersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SelectFolderViewModel @Inject constructor(
    private val getAddableFoldersUseCase: GetAddableFoldersUseCase,
    private val state: SavedStateHandle
) : ViewModel() {
    val folderList: StateFlow<List<AppListItem>> = state.getStateFlow(
        key = FOLDER_LIST_STATE_KEY, initialValue = emptyList()
    )

    val selectedFolderID: StateFlow<Long?> = state.getStateFlow(
        key = SELECTED_FOLDER_ID_STATE_KEY, initialValue = null
    )

    fun fetchFolders() {
        viewModelScope.launch {
            state[FOLDER_LIST_STATE_KEY] = getAddableFoldersUseCase.execute()
        }
    }

    fun toggleFolder(folder: AppListItem) {
        (folder as? AppListFolder)?.let {
            if (state.get<Long?>(SELECTED_FOLDER_ID_STATE_KEY)== folder.databaseID) {
                state[SELECTED_FOLDER_ID_STATE_KEY] = null
            } else {
                state[SELECTED_FOLDER_ID_STATE_KEY] = folder.databaseID
            }
        }
    }

}

private const val FOLDER_LIST_STATE_KEY = "folder_list"
private const val SELECTED_FOLDER_ID_STATE_KEY = "selected_folder"