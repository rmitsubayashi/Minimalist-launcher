package com.minimalistlauncher.ui.applist

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class HiddenApp(
    val databaseID: Long,
    val label: String,
    val packageName: String
) : Parcelable