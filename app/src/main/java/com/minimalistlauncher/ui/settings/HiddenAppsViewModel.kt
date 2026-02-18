package com.minimalistlauncher.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimalistlauncher.ui.applist.HiddenApp
import com.minimalistlauncher.ui.settings.usecase.GetHiddenAppsUseCase
import com.minimalistlauncher.ui.settings.usecase.UnhideHiddenAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HiddenAppsViewModel @Inject constructor(
    getHiddenAppsUseCase: GetHiddenAppsUseCase,
    private val unhideHiddenAppsUseCase: UnhideHiddenAppsUseCase
) : ViewModel() {
    val hiddenApps: StateFlow<List<HiddenApp>> = getHiddenAppsUseCase.execute().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun unhideHiddenApps(appsToUnhide: List<HiddenApp>) {
        viewModelScope.launch {
            unhideHiddenAppsUseCase.execute(appsToUnhide)
        }
    }

}