package com.minimalistlauncher.ui.settings.component

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.minimalistlauncher.ui.applist.AppListFolder
import com.minimalistlauncher.ui.applist.AppListItem
import com.minimalistlauncher.ui.settings.SelectFolderViewModel
import kotlinx.serialization.Serializable
import kotlin.math.min

@Composable
fun SelectFolderScreen(
    navigateToSelectAppScreen: (Long) -> Unit,
    navigateBack: () -> Unit,
    selectFolderViewModel: SelectFolderViewModel = hiltViewModel()
) {
    val folderListState = selectFolderViewModel.folderList.collectAsState()
    val selectedFolderIDState = selectFolderViewModel.selectedFolderID.collectAsState()

    LaunchedEffect(Unit) { selectFolderViewModel.fetchFolders() }

    Scaffold(
        topBar = {
            SelectFolderScreenAppBar(selectedFolderIDState.value, navigateToSelectAppScreen, navigateBack)
        }
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding)) {
            nodes(
                folderListState.value,
                0,
                selectedFolderIDState.value,
                { folder -> selectFolderViewModel.toggleFolder(folder) }
            )
        }
    }
}

private fun LazyListScope.nodes(
    nodes: List<AppListItem>,
    depth: Int,
    selectedFolderID: Long?,
    onClick: (AppListItem) -> Unit
) {
    nodes.forEach { node ->
        node(
            node,
            depth,
            selectedFolderID,
            onClick,
        )
    }
}

private fun LazyListScope.node(
    node: AppListItem,
    depth: Int,
    selectedFolderID: Long?,
    onClick: (AppListItem) -> Unit
) {
    if (node is AppListFolder) {
        val isSelected = node.databaseID == selectedFolderID
        item(key = node.databaseID) {
            ListItem(
                headlineContent = {
                    Text(
                        text = node.label,
                        modifier = Modifier.padding(start = 16.dp * depth)
                    )
                },
                colors = if (isSelected) {
                    ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        headlineColor = MaterialTheme.colorScheme.onSecondary
                    )
                } else {
                    ListItemDefaults.colors()
                },
                modifier = Modifier.clickable(
                    interactionSource = null,
                    indication = LocalIndication.current
                ) {
                    onClick(node)
                }.animateItem()
            )
        }

        // prevent deeply nested folders from breaking UI
        val nextDepth = min(depth + 1, 4)
        nodes(
            node.content,
            nextDepth,
            selectedFolderID,
            onClick
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectFolderScreenAppBar(
    selectedFolderID: Long?,
    navigateToSelectAppScreen: (Long) -> Unit,
    navigateBack: () -> Unit
) {
    TopAppBar(
        title = {
            Text("select folder")
        },
        navigationIcon = {
            IconButton(onClick = navigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null
                )
            }
        },
        actions = {
            IconButton(
                enabled = selectedFolderID != null,
                onClick = {
                    navigateToSelectAppScreen(selectedFolderID!!)
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    tint = MaterialTheme.colorScheme.onSurface,
                    contentDescription = null
                )
            }
        }
    )
}

@Serializable
object SelectFolderScreenArgs