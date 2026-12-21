package com.rahat.glasschat.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI

fun <T> iosSpring(
    duration: Float = 0.45f,
    bounce: Float = 0.0f,
    visibilityThreshold: T? = null
): SpringSpec<T> {
    val safeDuration = if (duration.isFinite() && duration > 0f) duration.coerceAtLeast(0.01f) else 0.45f
    val safeBounce = if (bounce.isFinite()) bounce else 0f
    val omega = (2.0 * PI) / safeDuration.toDouble()
    val rawStiffness = omega * omega
    val stiffness = if (rawStiffness.isFinite() && rawStiffness > 0.0) rawStiffness.toFloat() else 195f
    val dampingRatio = (1f - safeBounce).coerceIn(0.2f, 1.5f)
    return spring(
        dampingRatio = dampingRatio,
        stiffness = stiffness,
        visibilityThreshold = visibilityThreshold
    )
}

object AppleMotion {
    fun <T> smooth(duration: Float = 0.45f, bounce: Float = 0.0f): SpringSpec<T> =
        iosSpring(duration = duration, bounce = bounce)

    fun <T> snappy(duration: Float = 0.30f, bounce: Float = 0.14f): SpringSpec<T> =
        iosSpring(duration = duration, bounce = bounce)

    fun <T> bouncy(duration: Float = 0.42f, bounce: Float = 0.28f): SpringSpec<T> =
        iosSpring(duration = duration, bounce = bounce)

    fun <T> interactive(duration: Float = 0.22f, bounce: Float = 0.05f): SpringSpec<T> =
        iosSpring(duration = duration, bounce = bounce)

    fun <T> instant(duration: Float = 0.14f, bounce: Float = 0.0f): SpringSpec<T> =
        iosSpring(duration = duration, bounce = bounce)

    fun <T> gentle(duration: Float = 0.60f, bounce: Float = 0.0f): SpringSpec<T> =
        iosSpring(duration = duration, bounce = bounce)
}

fun Modifier.applePressScale(
    pressedScale: Float = 0.96f,
    glassBulge: Boolean = false,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    onClick: (() -> Unit)? = null
): Modifier = composed {
    val resolvedSource = interactionSource ?: remember { MutableInteractionSource() }
    val safePressedScale = if (pressedScale.isFinite()) pressedScale.coerceIn(0.75f, 1.05f) else 0.96f
    val scale = remember { Animatable(1f) }
    val bulgeFactor = remember { Animatable(0f) }
    var isPressed by remember { mutableStateOf(false) }

    LaunchedEffect(resolvedSource, enabled) {
        if (!enabled) {
            isPressed = false
            return@LaunchedEffect
        }
        try {
            resolvedSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> isPressed = true
                    is PressInteraction.Release, is PressInteraction.Cancel -> isPressed = false
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        }
    }

    LaunchedEffect(isPressed, safePressedScale, glassBulge, enabled) {
        val targetScale = if (enabled && isPressed) safePressedScale else 1f
        val targetBulge = if (enabled && isPressed && glassBulge) 1f else 0f
        val scaleSpec: SpringSpec<Float> = when {
            isPressed -> AppleMotion.interactive(duration = 0.16f, bounce = 0.0f)
            glassBulge -> AppleMotion.snappy(duration = 0.30f, bounce = 0.24f)
            else -> AppleMotion.snappy(duration = 0.26f, bounce = 0.12f)
        }
        val bulgeSpec: SpringSpec<Float> = if (isPressed) {
            AppleMotion.interactive(duration = 0.18f, bounce = 0.0f)
        } else {
            AppleMotion.bouncy(duration = 0.34f, bounce = 0.22f)
        }
        launch { scale.animateTo(targetScale, animationSpec = scaleSpec) }
        launch { bulgeFactor.animateTo(targetBulge, animationSpec = bulgeSpec) }
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = resolvedSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
    } else {
        Modifier
    }

    this
        .then(clickableModifier)
        .graphicsLayer {
            if (size.width <= 0f || size.height <= 0f) return@graphicsLayer
            val currentScale = if (scale.value.isFinite()) scale.value else 1f
            val currentBulge = if (bulgeFactor.value.isFinite()) bulgeFactor.value else 0f
            if (glassBulge) {
                scaleX = currentScale * (1f + 0.014f * currentBulge)
                scaleY = currentScale * (1f - 0.010f * currentBulge)
            } else {
                scaleX = currentScale
                scaleY = currentScale
            }
        }
}

fun Modifier.messageEntrance(
    key: Any = Unit,
    enabled: Boolean = true,
    delayMillis: Int = 0,
    offsetY: Dp = 18.dp,
    initialAlpha: Float = 0f,
    initialScale: Float = 0.975f
): Modifier = composed {
    val progress = remember(key) { Animatable(if (enabled) 0f else 1f) }
    LaunchedEffect(key, enabled, delayMillis) {
        if (!enabled) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        if (delayMillis > 0) delay(delayMillis.toLong())
        progress.animateTo(1f, animationSpec = AppleMotion.smooth(duration = 0.42f, bounce = 0.06f))
    }
    this.graphicsLayer {
        if (size.width <= 0f || size.height <= 0f) return@graphicsLayer
        val p = if (progress.value.isFinite()) progress.value.coerceIn(0f, 1.15f) else 1f
        val remaining = 1f - p
        translationY = offsetY.toPx() * remaining
        alpha = (initialAlpha + (1f - initialAlpha) * p).coerceIn(0f, 1f)
        val s = initialScale + (1f - initialScale) * p
        scaleX = s
        scaleY = s
    }
}
