package com.minimalistlauncher.ui.applist

import kotlinx.parcelize.Parcelize

@Parcelize
data class AppListFolder(
    val databaseID: Long,
    val label: String,
    val content: List<AppListItem>
): AppListItem
