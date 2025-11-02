package com.minimalistlauncher.ui.settings

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimalistlauncher.ui.applist.HiddenApp
import com.minimalistlauncher.ui.settings.usecase.GetHiddenAppsUseCase
import com.minimalistlauncher.ui.settings.usecase.UnhideHiddenAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HiddenAppsViewModel @Inject constructor(
    private val getHiddenAppsUseCase: GetHiddenAppsUseCase,
    private val unhideHiddenAppsUseCase: UnhideHiddenAppsUseCase,
    private val state: SavedStateHandle
) : ViewModel() {
    val hiddenApps: StateFlow<List<HiddenApp>> = state.getStateFlow(
        key = HIDDEN_APPS_KEY, initialValue = emptyList()
    )

    fun fetchHiddenApps() {
        viewModelScope.launch {
            state[HIDDEN_APPS_KEY] = getHiddenAppsUseCase.execute()
        }
    }

    fun unhideHiddenApps(appsToUnhide: List<HiddenApp>) {
        viewModelScope.launch {
            unhideHiddenAppsUseCase.execute(appsToUnhide)

            fetchHiddenApps()
        }
    }

}

private const val HIDDEN_APPS_KEY = "hidden_apps"