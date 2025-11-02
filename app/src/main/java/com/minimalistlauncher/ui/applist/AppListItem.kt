package com.minimalistlauncher.ui.applist

import android.os.Parcelable

interface AppListItem : Parcelable {
    companion object {
        const val NOT_IN_DATABASE_ID = -1L
    }
}