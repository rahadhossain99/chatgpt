package com.rahat.glasschat.motion

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

@Stable
class AppleHaptics(
    private val view: View,
    context: Context,
    enabled: Boolean = true,
    intensity: Float = 1f
) {
    var enabled: Boolean by mutableStateOf(enabled)
    var intensity: Float by mutableFloatStateOf(intensity.coerceIn(0f, 1f))
    private val vibrator: Vibrator? = resolveVibrator(context)

    fun tick() {
        if (!canFire()) return
        if (tryPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.35f * intensity)) return
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        view.performHapticFeedback(constant)
    }

    fun selection() {
        if (!canFire()) return
        if (tryPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.45f * intensity)) return
        val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.SEGMENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        view.performHapticFeedback(constant)
    }

    fun impactLight() {
        if (!canFire()) return
        if (tryPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.50f * intensity)) return
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    fun impactMedium() {
        if (!canFire()) return
        if (tryPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.72f * intensity)) return
        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
    }

    fun impactHeavy() {
        if (!canFire()) return
        if (tryPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 0.95f * intensity)) return
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }

    fun confirm() {
        if (!canFire()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        } else {
            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        }
    }

    fun reject() {
        if (!canFire()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view.performHapticFeedback(HapticFeedbackConstants.REJECT)
        } else {
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
    }

    private fun canFire(): Boolean = enabled && intensity > 0.01f

    private fun tryPrimitive(primitiveId: Int, scale: Float): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false
        val vib = vibrator ?: return false
        if (!vib.hasVibrator()) return false
        return runCatching {
            if (!vib.areAllPrimitivesSupported(primitiveId)) return false
            val effect = VibrationEffect.startComposition()
                .addPrimitive(primitiveId, scale.coerceIn(0.05f, 1f))
                .compose()
            vib.vibrate(effect)
            true
        }.getOrDefault(false)
    }

    companion object {
        private fun resolveVibrator(context: Context): Vibrator? = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }
}

val LocalAppleHaptics = staticCompositionLocalOf<AppleHaptics> {
    error("LocalAppleHaptics not provided")
}

@Composable
fun rememberAppleHaptics(
    enabled: Boolean = true,
    intensity: Float = 1f
): AppleHaptics {
    val view = LocalView.current
    val context = LocalContext.current
    return remember(view, context) {
        AppleHaptics(view = view, context = context, enabled = enabled, intensity = intensity)
    }.also {
        it.enabled = enabled
        it.intensity = intensity
    }
}
