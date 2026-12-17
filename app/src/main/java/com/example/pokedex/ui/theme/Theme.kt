package com.example.pokedex.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val ColoresClaros = lightColorScheme(
    primary = Color(0xFFB32635),
    secondary = Color(0xFF76565A),
    background = Color(0xFFFFF8F7),
    surface = Color(0xFFFFF8F7)
)

private val ColoresOscuros = darkColorScheme(
    primary = Color(0xFFFFB3B7)
)

@Composable
fun PokedexTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {

    val context = LocalContext.current

    val colores = when {

        dynamicColor &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {

            if (darkTheme)
                dynamicDarkColorScheme(context)
            else
                dynamicLightColorScheme(context)
        }

        darkTheme -> ColoresOscuros

        else -> ColoresClaros
    }

    MaterialTheme(
        colorScheme = colores,
        content = content
    )
}
