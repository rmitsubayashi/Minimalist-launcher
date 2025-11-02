package com.minimalistlauncher.ui.applist

import kotlinx.parcelize.Parcelize

@Parcelize
data class AppListApp(
    val databaseID: Long,
    val label: String,
    val packageName: String
): AppListItem
