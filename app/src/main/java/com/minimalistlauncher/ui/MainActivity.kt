package com.minimalistlauncher.ui

import android.app.ComponentCaller
import android.app.WallpaperManager
import android.content.Intent
import android.graphics.Canvas
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.createBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.minimalistlauncher.ui.applist.component.AppListScreen
import com.minimalistlauncher.ui.applist.component.AppListScreenArgs
import com.minimalistlauncher.ui.settings.component.AddAppListItemScreen
import com.minimalistlauncher.ui.settings.component.AddAppListItemScreenArgs
import com.minimalistlauncher.ui.settings.component.HiddenAppsScreen
import com.minimalistlauncher.ui.settings.component.HiddenAppsScreenArgs
import com.minimalistlauncher.ui.settings.component.SelectFolderScreen
import com.minimalistlauncher.ui.settings.component.SelectFolderScreenArgs
import com.minimalistlauncher.ui.settings.component.SettingsScreen
import com.minimalistlauncher.ui.settings.component.SettingsScreenArgs
import com.minimalistlauncher.ui.theme.MinimalistLauncherTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val mainActivityViewModel: MainActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val navController = rememberNavController()
            val colorSchemeState = mainActivityViewModel.colorSchemeState.collectAsStateWithLifecycle()

            val darkMode = isSystemInDarkTheme()
            LaunchedEffect(Unit) {
                mainActivityViewModel.updateDarkMode(darkMode)
            }

            colorSchemeState.value?.let { colorScheme ->
                MinimalistLauncherTheme(colorScheme) {

                    NavHost(
                        navController,
                        startDestination = AppListScreenArgs,
                        enterTransition = {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(500)
                            )
                        },
                        exitTransition = {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(500)
                            )
                        },
                        popEnterTransition = {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(500)
                            )
                        },
                        popExitTransition = {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(500)
                            )
                        }
                    ) {
                        composable<AppListScreenArgs> {
                            AppListScreen({ navController.navigate(SettingsScreenArgs) })
                        }
                        composable<SettingsScreenArgs> {
                            SettingsScreen(
                                { navController.navigate(SelectFolderScreenArgs) },
                                { navController.navigate(HiddenAppsScreenArgs) },
                                { navController.navigateUp() }
                            )
                        }
                        composable<SelectFolderScreenArgs> {
                            SelectFolderScreen(
                                { navController.navigate(AddAppListItemScreenArgs(it)) },
                                { navController.navigateUp() }
                            )
                        }
                        composable<HiddenAppsScreenArgs> {
                            HiddenAppsScreen(
                                { navController.navigateUp() }
                            )
                        }
                        composable<AddAppListItemScreenArgs> {
                            AddAppListItemScreen({ navController.navigateUp() })
                        }
                    }
                }
            }

            val updateWallpaperState = mainActivityViewModel.updateWallpaperState.collectAsState()
            updateWallpaperState.value?.let { colorInt ->
                val wallpaperManager = WallpaperManager.getInstance(LocalContext.current)
                val wallpaperBitmap = createBitmap(wallpaperManager.desiredMinimumWidth, wallpaperManager.desiredMinimumHeight)
                val canvas = Canvas(wallpaperBitmap)
                canvas.drawColor(colorInt)
                wallpaperManager.setBitmap(wallpaperBitmap, null, false, WallpaperManager.FLAG_SYSTEM)

                mainActivityViewModel.clearUpdateWallpaperState()
            }
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
        caller: ComponentCaller
    ) {
        super.onActivityResult(requestCode, resultCode, data, caller)
        when (requestCode) {
            REQUEST_CHANGE_LAUNCHER -> {
                if (resultCode == RESULT_OK) {

                }
            }
        }
    }

    companion object {
        const val REQUEST_CHANGE_LAUNCHER = 99
    }
}