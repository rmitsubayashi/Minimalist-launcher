package com.minimalistlauncher.ui.applist.component


import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.minimalistlauncher.ui.applist.AppListApp
import com.minimalistlauncher.ui.applist.AppListFolder
import com.minimalistlauncher.ui.applist.AppListItem
import com.minimalistlauncher.ui.applist.AppListViewModel
import kotlinx.serialization.Serializable
import kotlin.math.exp
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppListScreen(
    navigateToSettings: () -> Unit,
    appListViewModel: AppListViewModel = hiltViewModel()
) {
    val appListState = appListViewModel.appList.collectAsState()
    var longClickItem by remember { mutableStateOf<AppListItem?>(null) }
    val  context = LocalContext.current

    LaunchedEffect(Unit) {
        appListViewModel.fetchAppList()
    }

    LifecycleResumeEffect(Unit) {
        appListViewModel.checkForAppInstallsAndUninstalls()
        onPauseOrDispose {  }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            IconButton(
                onClick = navigateToSettings,
                modifier = Modifier.zIndex(1f).align(Alignment.TopEnd).padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    tint = MaterialTheme.colorScheme.primary,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }

            AppListList(
                appListState.value,
                { app ->
                    // this animation only works on some devices.
                    // can't figure out how to replicate on all devices (do we need root access with Quickstep?
                    // val animationOptions = ActivityOptions.makeCustomAnimation(context, R.anim.launch_app_animation, android.R.anim.fade_out)
                    // context.startActivity(context.packageManager.getLaunchIntentForPackage(app.packageName), animationOptions.toBundle())
                    context.startActivity(context.packageManager.getLaunchIntentForPackage(app.packageName))
                },
                { item -> longClickItem = item }
            )
            longClickItem?.let {
                AppItemBottomSheet(
                    it,
                    appListViewModel::deleteAppListItem,
                    appListViewModel::getAppShortcuts,
                    appListViewModel::changeAppListItemLabel,
                    appListViewModel::getDefaultAppLabel,
                    appListViewModel::hideApp,
                    { longClickItem = null }
                )
            }
        }

    }
}

@Composable
private fun AppListList(
    appList: List<AppListItem>,
    clickApp: (AppListApp) -> Unit,
    longClickListItem: (AppListItem) -> Unit
) {
    val expandedState = remember{ mutableStateSetOf<Long>() }

    BackHandler {
        if (expandedState.isNotEmpty()) {
            expandedState.clear()
        } else {
            // prevents back press from repeatedly showing screen
            // Do nothing
        }
    }

    LazyColumn(modifier = Modifier.animateContentSize()) {
        item { Spacer(Modifier.size(64.dp)) }
        nodes(
            appList,
            0,
            isExpanded = {
                expandedState.contains(it)
            },
            toggleExpanded = {
                if (expandedState.contains(it)) {
                    expandedState.remove(it)
                } else {
                    expandedState.add(it)
                }
            },
            clickApp = { app ->
                clickApp(app)
                expandedState.clear()
            },
            longClickListItem = longClickListItem
        )
    }
}

private fun LazyListScope.nodes(
    nodes: List<AppListItem>,
    depth: Int,
    isExpanded: (Long) -> Boolean,
    toggleExpanded: (Long) -> Unit,
    clickApp: (AppListApp) -> Unit,
    longClickListItem: (AppListItem) -> Unit
) {
    nodes.forEach { node ->
        node(
            node,
            depth,
            isExpanded = isExpanded,
            toggleExpanded = toggleExpanded,
            clickApp = clickApp,
            longClickListItem = longClickListItem
        )
    }
}

private fun LazyListScope.node(
    node: AppListItem,
    depth: Int,
    isExpanded: (Long) -> Boolean,
    toggleExpanded: (Long) -> Unit,
    clickApp: (AppListApp) -> Unit,
    longClickListItem: (AppListItem) -> Unit
) {
    if (node is AppListFolder) {
        item(key = node.databaseID) {

            ListItem(
                headlineContent = {
                    Text(
                        text = node.label,
                        style = if (depth == 0) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineSmall,
                    )
                },
                leadingContent = {
                    Icon(
                        imageVector = if (isExpanded(node.databaseID)) Icons.Rounded.Close else Icons.Rounded.Add,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 16.dp * depth),
                        contentDescription = null
                    )
                },
                modifier = Modifier
                    .combinedClickable(
                        interactionSource = null,
                        indication = LocalIndication.current,
                        onClick = {
                            toggleExpanded(node.databaseID)
                        },
                        onLongClick = {
                            longClickListItem(node)
                        }
                    )
                    .animateItem()
            )
        }
        if (isExpanded(node.databaseID)) {
            // prevent deeply nested folders from breaking UI
            val nextDepth = min(depth + 1, 4)
            nodes(
                node.content,
                nextDepth,
                isExpanded = isExpanded,
                toggleExpanded = toggleExpanded,
                clickApp = clickApp,
                longClickListItem = longClickListItem
            )
        }
    } else if (node is AppListApp) {
        item(key = node.databaseID.toString().plus(node.packageName)) {
            ListItem(
                headlineContent = {
                    Text(
                        text = node.label,
                        style = if (depth == 0) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(start = 32.dp * depth)
                    )
                },
                modifier = Modifier
                    .combinedClickable(
                        interactionSource = null,
                        indication = LocalIndication.current,
                        onClick = { clickApp(node) },
                        onLongClick = { longClickListItem(node) }
                    )
                    .animateItem(fadeInSpec = null, fadeOutSpec = null)
            )
        }
    }
}

@Serializable
object AppListScreenArgs