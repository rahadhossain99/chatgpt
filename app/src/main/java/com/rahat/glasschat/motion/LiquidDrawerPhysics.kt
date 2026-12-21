package com.rahat.glasschat.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
class LiquidDrawerState(
    private val scope: CoroutineScope
) {
    private val animProgress = Animatable(0f)

    val progress: Float
        get() = animProgress.value.coerceIn(0f, 1f)

    val isOpen: Boolean
        get() = animProgress.value > 0.5f

    val backgroundScale: Float
        get() = 1f - (0.06f * progress)

    val backgroundCornerRadius: Dp
        get() = (28f * progress).dp

    fun open() {
        scope.launch {
            animProgress.animateTo(1f, animationSpec = AppleMotion.smooth(duration = 0.40f, bounce = 0.04f))
        }
    }

    fun close() {
        scope.launch {
            animProgress.animateTo(0f, animationSpec = AppleMotion.smooth(duration = 0.36f, bounce = 0.0f))
        }
    }

    fun toggle() {
        if (isOpen) close() else open()
    }

    fun dragBy(deltaPx: Float, drawerWidthPx: Float) {
        if (drawerWidthPx <= 1f || !deltaPx.isFinite()) return
        val next = (animProgress.value + deltaPx / drawerWidthPx).coerceIn(0f, 1f)
        scope.launch { animProgress.snapTo(next) }
    }

    fun settle(velocityPxPerSec: Float, thresholdVelocityPx: Float) {
        val shouldOpen = when {
            velocityPxPerSec > thresholdVelocityPx -> true
            velocityPxPerSec < -thresholdVelocityPx -> false
            else -> animProgress.value > 0.38f
        }
        if (shouldOpen) open() else close()
    }
}

@Composable
fun rememberLiquidDrawerState(): LiquidDrawerState {
    val scope = rememberCoroutineScope()
    return remember(scope) { LiquidDrawerState(scope) }
}
