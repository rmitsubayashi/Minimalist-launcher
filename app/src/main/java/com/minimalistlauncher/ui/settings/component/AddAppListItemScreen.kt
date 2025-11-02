package com.minimalistlauncher.ui.settings.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.minimalistlauncher.ui.applist.AppListApp
import com.minimalistlauncher.ui.settings.AddAppListItemViewModel
import kotlinx.serialization.Serializable

@Composable
fun AddAppListItemScreen(
    navigateBack: () -> Unit,
    addAppListItemViewModel: AddAppListItemViewModel = hiltViewModel()
) {
    val snackBarHostState = remember { SnackbarHostState() }
    val appsListState = addAppListItemViewModel.appList.collectAsState()
    val (selectedAppListItemType, onAppListItemTypeSelected) = remember { mutableStateOf(AppListItemType.FOLDER) }
    val (selectedApp, onAppSelected) = remember { mutableStateOf<AppListApp?>(null) }
    var folderName by remember { mutableStateOf("") }

    val snackBarTextState = addAppListItemViewModel.snackBarText.collectAsState()
    snackBarTextState.value?.let { message ->
        LaunchedEffect(snackBarTextState) {
            snackBarHostState.showSnackbar(message)
            addAppListItemViewModel.clearSnackBarEvent()
        }
    }

    val successfullyAddedItemState = addAppListItemViewModel.successfullyAddedItem.collectAsState()
    successfullyAddedItemState.value?.let {
        LaunchedEffect(successfullyAddedItemState) {
            folderName = ""
            onAppSelected(null)
            addAppListItemViewModel.clearSuccessfullyAddedItemEvent()
        }
    }

    Scaffold(
        topBar = {
            AddAppListItemScreenAppBar {
                navigateBack()
            }
        },
        bottomBar = {
            Row(modifier = Modifier.navigationBarsPadding().background(MaterialTheme.colorScheme.surface)) {
                Button(
                    onClick = {
                        when (selectedAppListItemType) {
                            AppListItemType.APP -> addAppListItemViewModel.addApp(selectedApp)
                            AppListItemType.FOLDER -> addAppListItemViewModel.addFolder(folderName)
                        }
                    },
                    enabled = when (selectedAppListItemType) {
                        AppListItemType.APP -> selectedApp != null
                        AppListItemType.FOLDER -> folderName.isNotBlank()
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Text("Add")
                }
            }
        },
        snackbarHost = {
            SnackbarHost(snackBarHostState)
        },
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding)) {
            stickyHeader {
                Row(modifier = Modifier.selectableGroup().fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
                    Row(
                        Modifier.selectable(
                            selected = selectedAppListItemType == AppListItemType.APP,
                            onClick = { onAppListItemTypeSelected(AppListItemType.APP) },
                            role = Role.RadioButton
                        ).padding(16.dp)
                    ) {
                        RadioButton(
                            selected = selectedAppListItemType == AppListItemType.APP,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(
                                unselectedColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = "App",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    Row(
                        Modifier.selectable(
                            selected = selectedAppListItemType == AppListItemType.FOLDER,
                            onClick = { onAppListItemTypeSelected(AppListItemType.FOLDER) },
                            role = Role.RadioButton
                        ).padding(16.dp)
                    ) {
                        RadioButton(
                            selected = selectedAppListItemType == AppListItemType.FOLDER,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(
                                unselectedColor = MaterialTheme.colorScheme.primary
                            )

                        )
                        Text(
                            text = "Folder",
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                }
            }

            when (selectedAppListItemType) {
                AppListItemType.APP -> {
                    appsListState.value.forEach { app ->
                        item {
                            ListItem(
                                headlineContent = {
                                    Text(
                                        text = app.label,
                                        modifier = Modifier.padding(start = 16.dp)
                                    )
                                },
                                colors = if (selectedApp == app) {
                                    ListItemDefaults.colors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        headlineColor = MaterialTheme.colorScheme.onSecondary
                                    )
                                } else {
                                    ListItemDefaults.colors()
                                },
                                modifier = Modifier.clickable {
                                    onAppSelected(app)
                                }
                            )
                        }
                    }
                }

                AppListItemType.FOLDER -> {
                    item {
                        TextField(
                            value = folderName,
                            onValueChange = { folderName = it },
                            placeholder = { Text("folder name") },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                                unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                }
            }
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAppListItemScreenAppBar(
    navigateBack: () -> Unit
) {
    TopAppBar(
        title = {
            Text("add folder/app")
        },
        navigationIcon = {
            IconButton(onClick = navigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null
                )
            }
        }
    )
}

@Serializable
data class AddAppListItemScreenArgs(val folderID: Long)

private enum class AppListItemType { APP, FOLDER }