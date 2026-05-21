package com.example.vkusmobile.ui.theme

import android.app.Activity
import android.os.Build
import android.view.View
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val VkusLightColorScheme = lightColorScheme(
    primary = VkusBlue,
    onPrimary = VkusSurface,

    primaryContainer = VkusBlueSoft,
    onPrimaryContainer = VkusBlueDark,

    secondary = VkusOrange,
    onSecondary = VkusSurface,

    secondaryContainer = VkusOrangeSoft,
    onSecondaryContainer = VkusOrangeDark,

    tertiary = VkusOrange,
    onTertiary = VkusSurface,

    background = VkusBackground,
    onBackground = VkusText,

    surface = VkusSurface,
    onSurface = VkusText,

    surfaceVariant = VkusSurfaceSoft,
    onSurfaceVariant = VkusTextMuted,

    outline = VkusBorder,
    outlineVariant = VkusBorder,

    error = VkusDanger,
    onError = VkusSurface,

    errorContainer = VkusDangerSoft,
    onErrorContainer = VkusDanger
)

private val VkusShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VkusMobileTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    SideEffect {
        val activity = context as? Activity

        if (activity != null) {
            activity.window.statusBarColor = VkusBackground.toArgb()
            activity.window.navigationBarColor = VkusBackground.toArgb()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                activity.window.decorView.systemUiVisibility =
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
    }

    MaterialTheme(
        colorScheme = VkusLightColorScheme,
        typography = Typography,
        shapes = VkusShapes,
        content = content
    )
}