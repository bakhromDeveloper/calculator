package uz.bakhrom.calculator.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = IndigoLight,
    onPrimary = Color(0xFF0B1A6B),
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondaryContainer = ActionContainerDark,
    onSecondaryContainer = Chalk,
    background = Night,
    surface = Night,
    onBackground = Chalk,
    onSurface = Chalk,
    surfaceVariant = KeySurfaceDark,
    onSurfaceVariant = ChalkSoft,
)

private val LightColorScheme = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = OnIndigoContainer,
    secondaryContainer = ActionContainer,
    onSecondaryContainer = Ink,
    background = Paper,
    surface = Paper,
    onBackground = Ink,
    onSurface = Ink,
    surfaceVariant = KeySurface,
    onSurfaceVariant = InkSoft,
)

@Composable
fun CalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}