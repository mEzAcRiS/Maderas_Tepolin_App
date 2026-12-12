package com.cris.maderastepolinapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = VinoTepolin,
    onPrimary = BlancoPuro,
    primaryContainer = VinoContenedorClaro,
    onPrimaryContainer = VinoTepolin,
    secondary = OcreMadera,
    onSecondary = CarbonCorteza,
    secondaryContainer = OcreContenedorClaro,
    onSecondaryContainer = OcreSobreContenedorClaro,
    tertiary = VinoSuave,
    onTertiary = BlancoPuro,
    tertiaryContainer = VinoContenedorClaro,
    onTertiaryContainer = VinoTepolin,
    background = CremaAserrin,
    onBackground = CarbonCorteza,
    surface = BlancoPuro,
    onSurface = CarbonCorteza,
    surfaceVariant = ArenaSuperficie,
    onSurfaceVariant = CastorGrisaceo,
    outline = ArenaClaro,
    outlineVariant = ArenaBordeSuave,
    error = RojoCedro,
    onError = BlancoPuro,
    errorContainer = RojoCedroSuave,
    onErrorContainer = RojoCedroContenedor,
    scrim = Color.Black,
    inverseSurface = CarbonInverso,
    inverseOnSurface = CremaInversa,
    inversePrimary = NocheVinoPrimario,
    surfaceDim = ArenaSombra,
    surfaceBright = BlancoPuro,
    surfaceContainerLowest = BlancoPuro,
    surfaceContainerLow = BlancoCalido,
    surfaceContainer = ArenaContenedor,
    surfaceContainerHigh = ArenaSuperficieAlta,
    surfaceContainerHighest = ArenaSuperficieMax,
    surfaceTint = VinoTepolin,
)

private val DarkColorScheme = darkColorScheme(
    primary = NocheVinoPrimario,
    onPrimary = NocheSobreVino,
    primaryContainer = NocheVinoContenedor,
    onPrimaryContainer = NocheSobreVinoContenedor,
    secondary = NocheOcre,
    onSecondary = NocheSobreOcre,
    secondaryContainer = NocheOcreContenedor,
    onSecondaryContainer = NocheSobreOcreContenedor,
    tertiary = NocheVinoTerciario,
    onTertiary = NocheSobreTerciario,
    tertiaryContainer = NocheTerciarioContenedor,
    onTertiaryContainer = NocheSobreTerciarioContenedor,
    background = NocheFondo,
    onBackground = NocheTexto,
    surface = NocheSuperficie,
    onSurface = NocheTexto,
    surfaceVariant = NocheSuperficieVariante,
    onSurfaceVariant = NocheTextoSecundario,
    outline = NocheBorde,
    outlineVariant = NocheBordeSuave,
    error = NocheRojo,
    onError = NocheSobreRojo,
    errorContainer = NocheRojoContenedor,
    onErrorContainer = NocheSobreRojoContenedor,
    scrim = Color.Black,
    inverseSurface = NocheSuperficieInversa,
    inverseOnSurface = NocheSobreInverso,
    inversePrimary = VinoTepolin,
    surfaceDim = NocheFondo,
    surfaceBright = NocheSuperficieBrillante,
    surfaceContainerLowest = NocheSuperficieMin,
    surfaceContainerLow = NocheSuperficieBaja,
    surfaceContainer = NocheSuperficie,
    surfaceContainerHigh = NocheSuperficieAlta,
    surfaceContainerHighest = NocheSuperficieMax,
    surfaceTint = NocheVinoPrimario,
)

@Composable
fun MaderasTepolinAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val brandColors = if (darkTheme) DarkMaderasTepolinColors else LightMaderasTepolinColors

    CompositionLocalProvider(LocalMaderasTepolinColors provides brandColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
