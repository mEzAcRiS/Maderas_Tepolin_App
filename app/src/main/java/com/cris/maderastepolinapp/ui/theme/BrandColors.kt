package com.cris.maderastepolinapp.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class MaderasTepolinColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val accentText: Color,
)

val LightMaderasTepolinColors = MaderasTepolinColors(
    success = VerdePino,
    onSuccess = BlancoPuro,
    successContainer = VerdePinoSuave,
    onSuccessContainer = VerdePinoContenedor,
    warning = AmbarTexto,
    onWarning = BlancoPuro,
    warningContainer = AmbarSuave,
    onWarningContainer = AmbarContenedor,
    accentText = OcreTexto,
)

val DarkMaderasTepolinColors = MaderasTepolinColors(
    success = NocheVerde,
    onSuccess = NocheSobreVerde,
    successContainer = NocheVerdeContenedor,
    onSuccessContainer = NocheSobreVerdeContenedor,
    warning = NocheAmbar,
    onWarning = NocheSobreAmbar,
    warningContainer = NocheAmbarContenedor,
    onWarningContainer = NocheSobreAmbarContenedor,
    accentText = NocheOcre,
)

val LocalMaderasTepolinColors = staticCompositionLocalOf { LightMaderasTepolinColors }

object MaderasTepolinTheme {
    val colors: MaderasTepolinColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMaderasTepolinColors.current
}
