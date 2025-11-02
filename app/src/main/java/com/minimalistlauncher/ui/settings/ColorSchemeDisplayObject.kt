package com.minimalistlauncher.ui.settings

import android.os.Parcelable
import com.minimalistlauncher.ui.theme.CustomColorScheme
import kotlinx.parcelize.Parcelize

@Parcelize
data class ColorSchemeDisplayObject(
    val colorScheme: CustomColorScheme,
    val stringResID: Int,
    val primaryColor: Long,
    val secondaryColor: Long,
    val surfaceColor: Long,
    val onSurfaceColor: Long
): Parcelable
