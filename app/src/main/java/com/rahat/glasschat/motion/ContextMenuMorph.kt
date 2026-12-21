package com.rahat.glasschat.motion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin

@Composable
fun ContextMenuMorphContainer(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.TopEnd,
    content: @Composable BoxScope.() -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = AppleMotion.instant(duration = 0.16f)),
        exit = fadeOut(animationSpec = AppleMotion.instant(duration = 0.14f)),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.05f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = alignment) {
        AnimatedVisibility(
            visible = visible,
            enter = scaleIn(
                initialScale = 0.76f,
                transformOrigin = TransformOrigin(0.92f, 0.04f),
                animationSpec = AppleMotion.snappy(duration = 0.32f, bounce = 0.16f)
            ) + fadeIn(animationSpec = AppleMotion.instant(duration = 0.16f)),
            exit = scaleOut(
                targetScale = 0.84f,
                transformOrigin = TransformOrigin(0.92f, 0.04f),
                animationSpec = AppleMotion.instant(duration = 0.15f)
            ) + fadeOut(animationSpec = AppleMotion.instant(duration = 0.12f)),
            content = { Box(content = content) }
        )
    }
}
