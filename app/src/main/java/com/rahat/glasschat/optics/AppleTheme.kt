package com.rahat.glasschat.optics

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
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
    val drawerBackground: Color,
    val userBubble: Color,
    val accent: Color,
    val onAccent: Color,
    val puck: Color,
    val destructive: Color,
    val ink: Color,
    val secondary: Color,
    val separator: Color,
    val glassTint: Color,
    val isLight: Boolean
)

val LightAppleColors = AppleColors(
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    drawerBackground = Color(0xFFFAFAFC),
    userBubble = Color(0xFFEFF7F0),
    accent = Color(0xFF00C853),
    onAccent = Color(0xFFFFFFFF),
    puck = Color(0xFFF0F0F2),
    destructive = Color(0xFFFF3B30),
    ink = Color(0xFF111111),
    secondary = Color(0xFF6B7280),
    separator = Color(0xFFE5E7EB),
    // Calibrated 42% translucent white so real blur & AGSL lens refraction shine through!
    glassTint = Color(0x6BFFFFFF),
    isLight = true
)

val DarkAppleColors = AppleColors(
    background = Color(0xFF0B0B0D),
    surface = Color(0xFF1C1C1E),
    drawerBackground = Color(0xFF121215),
    userBubble = Color(0xFF16301E),
    accent = Color(0xFF00E676),
    onAccent = Color(0xFF002910),
    puck = Color(0xFF2C2C2E),
    destructive = Color(0xFFFF453A),
    ink = Color(0xFFF5F5F7),
    secondary = Color(0xFF9CA3AF),
    separator = Color(0xFF3A3A3C),
    // iOS 26 dark glass = subtle +15% white lift, not dark smoke
    glassTint = Color(0x26FFFFFF),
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
    val vibrancy: Float = 1.85f,
    val blurRadiusDp: Float = 8f,
    val scrollBlurRadiusDp: Float = 18f,
    val lensHeightFraction: Float = 0.65f,
    val lensAmountFraction: Float = 0.85f,
    val chromaticAberration: Boolean = true,
    val depthEffect: Boolean = true,
    val tintAlphaLight: Float = 0.42f,
    val tintAlphaDark: Float = 0.16f
)

val LocalAppleGlassConfig = staticCompositionLocalOf { AppleGlassConfig() }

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

val GlassChatFontFamily: FontFamily = FontFamily.SansSerif

val GlassChatTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = GlassChatFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 27.sp
    ),
    titleLarge = TextStyle(
        fontFamily = GlassChatFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.5.sp
    ),
    titleMedium = TextStyle(
        fontFamily = GlassChatFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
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
