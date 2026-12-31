package shub39.tiffin.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Tiffin brand palette: saffron/terracotta primary, toasted cumin secondary,
// curry-leaf green tertiary, warm cream surfaces.
private val Saffron = Color(0xFF9A4400)
private val SaffronLight = Color(0xFFFFB68B)
private val TerracottaContainer = Color(0xFFFFDBC7)
private val TerracottaDark = Color(0xFF7A3400)
private val Espresso = Color(0xFF341100)
private val EspressoDark = Color(0xFF542100)

private val Cumin = Color(0xFF77574A)
private val CuminLight = Color(0xFFE7BEB0)
private val CuminContainer = Color(0xFFFFDBCF)
private val CuminDark = Color(0xFF5D4034)
private val CuminOnDark = Color(0xFF2C160C)
private val CuminOnContainerDark = Color(0xFF442A1F)

private val CurryLeaf = Color(0xFF2E6B3B)
private val CurryLeafLight = Color(0xFF97D5A2)
private val CurryLeafContainer = Color(0xFFB2F1BC)
private val CurryLeafDark = Color(0xFF145227)
private val CurryLeafOnDark = Color(0xFF00210B)
private val CurryLeafOnContainerDark = Color(0xFF003917)

private val Cream = Color(0xFFFFF8F5)
private val CreamLow = Color(0xFFFFF1EA)
private val CreamContainer = Color(0xFFFCEAE1)
private val CreamHigh = Color(0xFFF6E4DC)
private val CreamHighest = Color(0xFFF0DFD7)
private val CreamDim = Color(0xFFE6D7CF)
private val Ink = Color(0xFF221A15)
private val InkSoft = Color(0xFF52443C)
private val LineSoft = Color(0xFFD7C2B8)
private val Line = Color(0xFF85736A)

private val Night = Color(0xFF1A120D)
private val NightLow = Color(0xFF221A15)
private val NightContainer = Color(0xFF271E19)
private val NightHigh = Color(0xFF322822)
private val NightHighest = Color(0xFF3D332C)
private val NightBright = Color(0xFF443A33)
private val NightSoft = Color(0xFFF0DFD7)
private val NightSoftVariant = Color(0xFFD7C2B8)
private val NightOutline = Color(0xFF9F8D83)

private val ErrorRed = Color(0xFFBA1A1A)
private val ErrorRedLight = Color(0xFFFFB4AB)
private val ErrorContainer = Color(0xFFFFDAD6)
private val ErrorContainerDark = Color(0xFF93000A)

val TiffinLightColors: ColorScheme = lightColorScheme(
    primary = Saffron,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = Espresso,
    inversePrimary = SaffronLight,
    secondary = Cumin,
    onSecondary = Color.White,
    secondaryContainer = CuminContainer,
    onSecondaryContainer = CuminOnDark,
    tertiary = CurryLeaf,
    onTertiary = Color.White,
    tertiaryContainer = CurryLeafContainer,
    onTertiaryContainer = CurryLeafOnDark,
    background = Cream,
    onBackground = Ink,
    surface = Cream,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF4DED3),
    onSurfaceVariant = InkSoft,
    surfaceTint = Saffron,
    inverseSurface = Color(0xFF382E28),
    inverseOnSurface = Color(0xFFFFEDE5),
    outline = Line,
    outlineVariant = LineSoft,
    scrim = Color(0xFF000000),
    surfaceBright = Cream,
    surfaceDim = CreamDim,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = CreamLow,
    surfaceContainer = CreamContainer,
    surfaceContainerHigh = CreamHigh,
    surfaceContainerHighest = CreamHighest,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = Color(0xFF410002),
)

val TiffinDarkColors: ColorScheme = darkColorScheme(
    primary = SaffronLight,
    onPrimary = EspressoDark,
    primaryContainer = TerracottaDark,
    onPrimaryContainer = TerracottaContainer,
    inversePrimary = Saffron,
    secondary = CuminLight,
    onSecondary = CuminOnContainerDark,
    secondaryContainer = CuminDark,
    onSecondaryContainer = CuminContainer,
    tertiary = CurryLeafLight,
    onTertiary = CurryLeafOnContainerDark,
    tertiaryContainer = CurryLeafDark,
    onTertiaryContainer = CurryLeafContainer,
    background = Night,
    onBackground = NightSoft,
    surface = Night,
    onSurface = NightSoft,
    surfaceVariant = InkSoft,
    onSurfaceVariant = NightSoftVariant,
    surfaceTint = SaffronLight,
    inverseSurface = NightSoft,
    inverseOnSurface = NightLow,
    outline = NightOutline,
    outlineVariant = InkSoft,
    scrim = Color(0xFF000000),
    surfaceBright = NightBright,
    surfaceDim = Night,
    surfaceContainerLowest = Color(0xFF140C08),
    surfaceContainerLow = NightLow,
    surfaceContainer = NightContainer,
    surfaceContainerHigh = NightHigh,
    surfaceContainerHighest = NightHighest,
    error = ErrorRedLight,
    onError = Color(0xFF690005),
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorContainer,
)
