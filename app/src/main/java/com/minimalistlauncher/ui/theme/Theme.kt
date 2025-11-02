package com.minimalistlauncher.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

enum class CustomColorScheme(val dbID: Int) {
    NATURAL(0), NATURAL_DARK(1),
    BUBBLEGUM(2), BUBBLEGUM_DARK(3),
    EARTHY(4), EARTHY_DARK(5),
    NEWSPAPER(6), NEWSPAPER_DARK(7);

    companion object {
        val DEFAULT = NATURAL
        val DEFAULT_DARK = NATURAL_DARK
    }
}

val NaturalColorScheme = lightColorScheme(
    primary = NaturalGreen300,
    onPrimary = NaturalGreen50,
    secondary = NaturalOrange300,
    onSecondary = NaturalOrange50,
    background = NaturalGreen50,
    onBackground = NaturalGreen700,
    surface = NaturalGreen50,
    onSurface = NaturalGreen700,
    surfaceVariant = NaturalOrange50,
    onSurfaceVariant = NaturalOrange700,
)

private val NaturalDarkColorScheme = darkColorScheme(
    primary = NaturalGreen300,
    onPrimary = NaturalGreen50,
    secondary = NaturalOrange500,
    onSecondary = NaturalOrange50,
    background = DarkModeBackgroundGray,
    onBackground = NaturalGreen50,
    surface = DarkModeBackgroundGray,
    onSurface = NaturalGreen50,
    surfaceVariant = NaturalGreenGray,
    onSurfaceVariant = NaturalGreen50,
)

val BubbleGumColorScheme = lightColorScheme(
    primary = BubbleGumPink300,
    onPrimary = BubbleGumPink50,
    secondary = BubbleGumBlue300,
    onSecondary = BubbleGumPink50,
    background = BubbleGumPink50,
    onBackground = BubbleGumPink700,
    surface = BubbleGumPink50,
    onSurface = BubbleGumPink700,
    surfaceVariant = BubbleGumBlue50,
    onSurfaceVariant = BubbleGumBlue700,
)

private val BubbleGumDarkColorScheme = darkColorScheme(
    primary = BubbleGumPink300,
    onPrimary = BubbleGumPink50,
    secondary = BubbleGumBlue300,
    onSecondary = BubbleGumBlue50,
    background = DarkModeBackgroundGray,
    onBackground = BubbleGumPink50,
    surface = DarkModeBackgroundGray,
    onSurface = BubbleGumPink50,
    surfaceVariant = BubbleGumPinkGray,
    onSurfaceVariant = BubbleGumPink50,
)

val EarthyColorScheme = lightColorScheme(
    primary = EarthyBrown300,
    onPrimary = EarthyBrown50,
    secondary = EarthyOrange300,
    onSecondary = EarthyBrown50,
    background = EarthyBrown50,
    onBackground = EarthyBrown700,
    surface = EarthyBrown50,
    onSurface = EarthyBrown700,
    surfaceVariant = EarthyOrange50,
    onSurfaceVariant = EarthyOrange700,
)

private val EarthyDarkColorScheme = darkColorScheme(
    primary = EarthyBrown300,
    onPrimary = EarthyBrown50,
    secondary = EarthyOrange700,
    onSecondary = EarthyOrange50,
    background = DarkModeBackgroundGray,
    onBackground = EarthyBrown50,
    surface = DarkModeBackgroundGray,
    onSurface = EarthyBrown50,
    surfaceVariant = EarthyBrownGray,
    onSurfaceVariant = EarthyBrown50,
)

val NewspaperColorScheme = lightColorScheme(
    primary = NewspaperBlueGray500,
    onPrimary = NewspaperBlueGray50,
    secondary = NewspaperOrangeGray500,
    onSecondary = NewspaperBlueGray50,
    background = NewspaperBlueGray50,
    onBackground = NewspaperBlueGray700,
    surface = NewspaperBlueGray50,
    onSurface = NewspaperBlueGray700,
    surfaceVariant = NewspaperOrangeGray50,
    onSurfaceVariant = NewspaperOrangeGray700,
)

private val NewspaperDarkColorScheme = darkColorScheme(
    primary = NewspaperBlueGray500,
    onPrimary = NewspaperBlueGray50,
    secondary = NewspaperOrangeGray700,
    onSecondary = NewspaperOrangeGray50,
    background = DarkModeBackgroundGray,
    onBackground = NewspaperBlueGray50,
    surface = DarkModeBackgroundGray,
    onSurface = NewspaperBlueGray50,
    surfaceVariant = NewspaperBlueGray,
    onSurfaceVariant = NewspaperBlueGray50,
)

// when adding colors, don't forget to add to ColorSchemeDisplayObject

fun mapCustomColorSchemeToColors(customColorScheme: CustomColorScheme): ColorScheme {
    return when(customColorScheme) {
        CustomColorScheme.NATURAL -> NaturalColorScheme
        CustomColorScheme.NATURAL_DARK -> NaturalDarkColorScheme
        CustomColorScheme.BUBBLEGUM -> BubbleGumColorScheme
        CustomColorScheme.BUBBLEGUM_DARK -> BubbleGumDarkColorScheme
        CustomColorScheme.EARTHY -> EarthyColorScheme
        CustomColorScheme.EARTHY_DARK -> EarthyDarkColorScheme
        CustomColorScheme.NEWSPAPER -> NewspaperColorScheme
        CustomColorScheme.NEWSPAPER_DARK -> NewspaperDarkColorScheme
    }
}

@Composable
fun MinimalistLauncherTheme(
    colorScheme: CustomColorScheme,
    content: @Composable () -> Unit
) {
    val colorSchemeColors = mapCustomColorSchemeToColors(colorScheme)

    MaterialTheme(
        colorScheme = colorSchemeColors,
        typography = Typography,
        content = content
    )
}