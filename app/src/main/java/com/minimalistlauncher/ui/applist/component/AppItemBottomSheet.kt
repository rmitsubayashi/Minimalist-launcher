package com.minimalistlauncher.ui.applist.component

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Process
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.net.toUri
import com.minimalistlauncher.R
import com.minimalistlauncher.ui.applist.AppListApp
import com.minimalistlauncher.ui.applist.AppListFolder
import com.minimalistlauncher.ui.applist.AppListItem
import com.minimalistlauncher.ui.applist.AppShortcut

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppItemBottomSheet(
    appItem: AppListItem,
    deleteAppListItem: (AppListItem) -> Unit,
    getAppShortcuts: (AppListApp) -> List<AppShortcut>,
    changeLabel: (AppListItem, String) -> Unit,
    getDefaultLabel: (AppListApp) -> String?,
    hideApp: (AppListApp) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val longClickSheetState = rememberModalBottomSheetState()
    val changeLabelDialogOpen = remember { mutableStateOf(false) }
    ModalBottomSheet(
        onDismissRequest = {
            onDismiss()
        },
        sheetState = longClickSheetState,
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    ) {
        LazyColumn {
            val databaseID = when (appItem) {
                is AppListApp -> appItem.databaseID
                is AppListFolder -> appItem.databaseID
                else -> throw TypeCastException()
            }
            if (databaseID != AppListItem.NOT_IN_DATABASE_ID) {
                item {
                    ListItem(
                        headlineContent = {
                            Text("Remove from Home Screen")
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            headlineColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.clickable {
                            deleteAppListItem(appItem)
                            onDismiss()
                        }
                    )
                }

                item {
                    ListItem(
                        headlineContent = {
                            Text("Change Label")
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            headlineColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.clickable {
                            changeLabelDialogOpen.value = true
                        }
                    )
                }
            }
            if (appItem is AppListApp) {
                item {
                    ListItem(
                        headlineContent = {
                            Text("Application Info")
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            headlineColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.clickable {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            intent.data = "package:${appItem.packageName}".toUri()
                            context.startActivity(intent)
                            onDismiss()
                        }
                    )
                }

                item {
                    ListItem(
                        headlineContent = {
                            Text("Hide App")
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            headlineColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.clickable {
                            hideApp(appItem)
                            onDismiss()
                        }
                    )
                }

                val shortcuts = getAppShortcuts(appItem)
                for (shortcut in shortcuts) {
                    item {
                        ListItem(
                            headlineContent = {
                                Text(shortcut.label)
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                headlineColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.clickable {
                                val launcherService = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
                                launcherService.startShortcut(shortcut.packageName, shortcut.id, null, null,
                                    Process.myUserHandle())
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }

    if (changeLabelDialogOpen.value) {
        ChangeLabelDialog(
            appItem,
            changeLabel,
            getDefaultLabel,
            onDismiss = {
                changeLabelDialogOpen.value = false
                onDismiss()
            }
        )
    }
}

@Composable
private fun ChangeLabelDialog(
    appItem: AppListItem,
    changeLabel: (AppListItem, String) -> Unit,
    getDefaultLabel: (AppListApp) -> String?,
    onDismiss: () -> Unit
) {
    val newLabel = remember { mutableStateOf("") }
    Dialog({ onDismiss() }) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                TextField(
                    value = newLabel.value,
                    onValueChange = { newLabel.value = it },
                    placeholder = { Text("Label Text") },
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (appItem is AppListApp) {
                        TextButton(
                            onClick = {
                                newLabel.value = getDefaultLabel(appItem) ?: ""
                            }
                        ) {
                            Text("Default Label")
                        }
                    }
                    TextButton(
                        onClick = { onDismiss() }
                    ) {
                        Text(stringResource(R.string.dialog_cancel))
                    }
                    TextButton(
                        onClick = {
                            changeLabel(appItem, newLabel.value)
                            onDismiss()
                        },
                        enabled = newLabel.value.isNotBlank()
                    ) {
                        Text(stringResource(R.string.dialog_confirm))
                    }

                }
            }

        }
    }
}