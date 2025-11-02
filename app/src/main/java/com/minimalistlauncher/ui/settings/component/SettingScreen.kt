package com.minimalistlauncher.ui.settings.component

import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.minimalistlauncher.R
import com.minimalistlauncher.ui.DummyLauncherActivity
import com.minimalistlauncher.ui.MainActivity
import com.minimalistlauncher.ui.settings.SettingsViewModel
import kotlinx.serialization.Serializable

@Composable
fun SettingsScreen(
    navigateToSelectFolderScreen: () -> Unit,
    navigateToHiddenAppsScreen: () -> Unit,
    navigateBack: () -> Unit,
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val colorSchemeDisplayObjectState = settingsViewModel.colorScheme.collectAsState()
    val changeColorSchemeDialogOpen = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { settingsViewModel.loadSettings() }

    Scaffold (
        topBar = {
            SettingsScreenAppBar {
                navigateBack()
            }
        }
    ){ innerPadding ->
        val context = LocalContext.current
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize()
        ) {
            item {
                ListItem(
                    headlineContent = {
                        Text("Add App/Folder to Home Screen")
                    },
                    modifier = Modifier.clickable {
                        navigateToSelectFolderScreen()
                    }
                )
            }
            item {
                SetDefaultLauncherListItem()
            }
            item {
                ListItem(
                    headlineContent = {
                        Text(stringResource(R.string.color_scheme_setting))
                    },
                    trailingContent = {
                        colorSchemeDisplayObjectState.value?.let {
                            Text(stringResource(it.stringResID))
                        }
                    },
                    modifier = Modifier.clickable {
                        changeColorSchemeDialogOpen.value = true
                    }
                )
            }
            item {
                ListItem(
                    headlineContent = {
                        Text("Hidden Apps")
                    },
                    modifier = Modifier.clickable {
                        navigateToHiddenAppsScreen()
                    }
                )
            }
            item {
                ListItem(
                    headlineContent = {
                        Text("System Settings")
                    },
                    modifier = Modifier.clickable {
                        val intent = Intent(Settings.ACTION_SETTINGS)
                        context.startActivity(intent)
                    }
                )
            }
        }

        if (changeColorSchemeDialogOpen.value ) {
            colorSchemeDisplayObjectState.value?.let { currentSetting ->
                ChangeColorSchemeDialog(
                    settingsViewModel.colorSchemeDisplayObjects,
                    currentSetting,
                    settingsViewModel::setColorScheme,
                    { changeColorSchemeDialogOpen.value = false }
                )
            }

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenAppBar(
    navigateBack: () -> Unit
) {
    TopAppBar(
        title = {
            Text("Settings")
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

@Composable
fun SetDefaultLauncherListItem() {
    val context = LocalContext.current
    val activity = LocalActivity.current ?: return
    ListItem(
        headlineContent = {
            Text("Switch Default Launcher")
        },
        modifier = Modifier.clickable {
            val launcherIntent = Intent(Intent.ACTION_MAIN)
            launcherIntent.addCategory(Intent.CATEGORY_HOME)
            val resolveInfo = context.packageManager.resolveActivity(launcherIntent, PackageManager.MATCH_DEFAULT_ONLY)
            val launcherPackageName = resolveInfo?.activityInfo?.packageName

            if (context.packageName == launcherPackageName) {
                val componentName = ComponentName(context, DummyLauncherActivity::class.java)
                context.packageManager.setComponentEnabledSetting(
                    componentName,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
                )
                val selector = Intent(Intent.ACTION_MAIN)
                selector.addCategory(Intent.CATEGORY_HOME)
                context.startActivity(selector)
                context.packageManager.setComponentEnabledSetting(
                    componentName,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            } else {
                val roleManager = context.getSystemService(Context.ROLE_SERVICE) as RoleManager
                if (roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                    activity.startActivityForResult(intent, MainActivity.REQUEST_CHANGE_LAUNCHER)
                }
            }
        }
    )
}

@Serializable
object SettingsScreenArgs