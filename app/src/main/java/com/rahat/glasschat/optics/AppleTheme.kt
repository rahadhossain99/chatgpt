package com.rahat.glasschat.optics

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class AppleColors(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val userBubble: Color,
    val accent: Color,
    val onAccent: Color,
    val puck: Color,
    val destructive: Color,
    val ink: Color,
    val secondary: Color,
    val separator: Color,
    val glassTint: Color,
    val glassBorderSpecular: Color,
    val glassBorderOuter: Color,
    val isLight: Boolean
)

val LightAppleColors = AppleColors(
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFFFFFF),
    userBubble = Color(0xFFEFF7F0),
    accent = Color(0xFF00C853),
    onAccent = Color(0xFFFFFFFF),
    puck = Color(0xFFF0F0F2),
    destructive = Color(0xFFFF3B30),
    ink = Color(0xFF111111),
    secondary = Color(0xFF6B7280),
    separator = Color(0xFFE5E7EB),
    glassTint = Color(0xCCFFFFFF),
    glassBorderSpecular = Color(0xEBFFFFFF),
    glassBorderOuter = Color(0x1C000000),
    isLight = true
)

val DarkAppleColors = AppleColors(
    background = Color(0xFF000000),
    surface = Color(0xFF1C1C1E),
    surfaceElevated = Color(0xFF2C2C2E),
    userBubble = Color(0xFF16301E),
    accent = Color(0xFF00E676),
    onAccent = Color(0xFF002910),
    puck = Color(0xFF2C2C2E),
    destructive = Color(0xFFFF453A),
    ink = Color(0xFFF5F5F7),
    secondary = Color(0xFF9CA3AF),
    separator = Color(0xFF3A3A3C),
    glassTint = Color(0x991C1C1E),
    glassBorderSpecular = Color(0x66FFFFFF),
    glassBorderOuter = Color(0x33000000),
    isLight = false
)

val LocalAppleColors = staticCompositionLocalOf { LightAppleColors }
val AppleSeparatorThickness: Dp = 0.5.dp

enum class GlassStyle {
    LIQUID,
    BLUR,
    TRANSPARENT
}

enum class GlassRenderTier {
    LIQUID_AGSL,
    BLUR_RENDER_EFFECT,
    FROSTED_FALLBACK,
    OPAQUE_ACCESSIBLE
}

@Immutable
data class AppleGlassConfig(
    val style: GlassStyle = GlassStyle.LIQUID,
    val vibrancy: Float = 1.8f,
    val blurRadiusDp: Float = 5f,
    val lensHeightFraction: Float = 0.60f,
    val lensAmountFraction: Float = 0.69f,
    val chromaticAberration: Boolean = false,
    val depthEffect: Boolean = false,
    val outerRimAlphaLight: Float = 0.11f,
    val outerRimAlphaDark: Float = 0.20f
)

val LocalAppleGlassConfig = staticCompositionLocalOf { AppleGlassConfig() }

fun isAppleGlassAllowed(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
    val activityManager = context.getSystemService(ActivityManager::class.java)
    if (activityManager?.isLowRamDevice == true) return false
    val powerManager = context.getSystemService(PowerManager::class.java)
    if (powerManager?.isPowerSaveMode == true) return false
    return true
}

fun resolveGlassRenderTier(
    context: Context,
    style: GlassStyle
): GlassRenderTier {
    val powerManager = context.getSystemService(PowerManager::class.java)
    if (powerManager?.isPowerSaveMode == true) return GlassRenderTier.OPAQUE_ACCESSIBLE
    val activityManager = context.getSystemService(ActivityManager::class.java)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || activityManager?.isLowRamDevice == true) {
        return GlassRenderTier.FROSTED_FALLBACK
    }
    if (style == GlassStyle.TRANSPARENT) return GlassRenderTier.FROSTED_FALLBACK
    return if (style == GlassStyle.LIQUID && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        GlassRenderTier.LIQUID_AGSL
    } else {
        GlassRenderTier.BLUR_RENDER_EFFECT
    }
}

fun glassResolutionScale(blurRadiusDp: Float): Float {
    if (blurRadiusDp <= 1f) return 1.0f
    val t = ((blurRadiusDp - 1f) / 23f).coerceIn(0f, 1f)
    return (1.0f - (0.70f * t)).coerceIn(0.30f, 1.0f)
}

// Drop in Noto Sans Bengali or Anek Bangla font files under res/font/ when desired.
val GlassChatFontFamily: FontFamily = FontFamily.SansSerif

fun TextStyle.withTabularNumbers(): TextStyle = copy(fontFeatureSettings = "tnum")

val GlassChatTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = GlassChatFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.4.sp,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontFamily = GlassChatFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.3.sp
    ),
    titleMedium = TextStyle(
        fontFamily = GlassChatFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 21.6.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = GlassChatFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 25.6.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = GlassChatFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 24.sp
    ),
    bodySmall = TextStyle(
        fontFamily = GlassChatFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 20.8.sp
    ),
    labelLarge = TextStyle(
        fontFamily = GlassChatFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = GlassChatFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelSmall = TextStyle(
        fontFamily = GlassChatFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun GlassChatTheme(
    darkTheme: Boolean = false,
    glassConfig: AppleGlassConfig = AppleGlassConfig(),
    content: @Composable () -> Unit
) {
    val appleColors = if (darkTheme) DarkAppleColors else LightAppleColors
    val materialScheme = if (darkTheme) {
        darkColorScheme(
            primary = appleColors.accent,
            onPrimary = appleColors.onAccent,
            background = appleColors.background,
            onBackground = appleColors.ink,
            surface = appleColors.surface,
            onSurface = appleColors.ink,
            surfaceVariant = appleColors.puck,
            onSurfaceVariant = appleColors.secondary,
            error = appleColors.destructive,
            outlineVariant = appleColors.separator
        )
    } else {
        lightColorScheme(
            primary = appleColors.accent,
            onPrimary = appleColors.onAccent,
            background = appleColors.background,
            onBackground = appleColors.ink,
            surface = appleColors.surface,
            onSurface = appleColors.ink,
            surfaceVariant = appleColors.puck,
            onSurfaceVariant = appleColors.secondary,
            error = appleColors.destructive,
            outlineVariant = appleColors.separator
        )
    }

    CompositionLocalProvider(
        LocalAppleColors provides appleColors,
        LocalAppleGlassConfig provides glassConfig
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = GlassChatTypography,
            content = content
        )
    }
}
