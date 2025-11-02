package com.minimalistlauncher.ui.settings.component

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.minimalistlauncher.ui.applist.HiddenApp
import com.minimalistlauncher.ui.settings.HiddenAppsViewModel
import kotlinx.serialization.Serializable

@Composable
fun HiddenAppsScreen(
    navigateBack: () -> Unit,
    hiddenAppsViewModel: HiddenAppsViewModel = hiltViewModel()
) {
    val hiddenAppsState = hiddenAppsViewModel.hiddenApps.collectAsState()
    val selectedApps = remember { mutableStateSetOf<HiddenApp>() }

    LaunchedEffect(Unit) { hiddenAppsViewModel.fetchHiddenApps() }

    val context = LocalContext.current

    Scaffold(
        topBar = {
            HiddenAppsScreenAppBar(navigateBack)
        },
        bottomBar = {
            Row(modifier = Modifier.navigationBarsPadding().background(MaterialTheme.colorScheme.surface)) {
                Button(
                    onClick = {
                        hiddenAppsViewModel.unhideHiddenApps(selectedApps.toList())
                        selectedApps.clear()
                    },
                    enabled = selectedApps.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Text("Unhide")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding)) {
            for (hiddenApp in hiddenAppsState.value) {
                item {
                    ListItem(
                        headlineContent = {
                            Text(text = hiddenApp.label)
                        },
                        colors = if (selectedApps.contains(hiddenApp)) {
                            ListItemDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                headlineColor = MaterialTheme.colorScheme.onSecondary
                            )
                        } else {
                            ListItemDefaults.colors()
                        },
                        modifier = Modifier.combinedClickable(
                            interactionSource = null,
                            indication = LocalIndication.current,
                            onClick = {
                                if (selectedApps.contains(hiddenApp)) {
                                    selectedApps.remove(hiddenApp)
                                } else {
                                    selectedApps.add(hiddenApp)
                                }
                            },
                            onLongClick = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                intent.data = "package:${hiddenApp.packageName}".toUri()
                                context.startActivity(intent)
                            }
                        ).animateItem()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiddenAppsScreenAppBar(navigateBack: () -> Unit) {
    TopAppBar(
        title = {
            Text("Hidden Apps")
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
object HiddenAppsScreenArgs