package com.rahat.glasschat.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahat.glasschat.motion.AppleMotion
import com.rahat.glasschat.motion.LocalAppleHaptics
import com.rahat.glasschat.motion.applePressScale
import com.rahat.glasschat.optics.LayerBackdropState
import com.rahat.glasschat.optics.LocalAppleColors
import com.rahat.glasschat.optics.LocalAppleGlassConfig
import com.rahat.glasschat.optics.appleLiquidGlass

@Composable
fun ComposerBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onAttachClick: () -> Unit,
    onMicClick: () -> Unit,
    onModelClick: () -> Unit,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    backdrop: LayerBackdropState,
    modifier: Modifier = Modifier,
    modelBadgeNumber: String = "6",
    modelBadgeName: String = "Instant",
    focusRequester: FocusRequester = remember { FocusRequester() }
) {
    val colors = LocalAppleColors.current
    val glassConfig = LocalAppleGlassConfig.current
    val haptics = LocalAppleHaptics.current
    var isFocused by remember { mutableStateOf(false) }
    val expanded = isExpanded || isFocused || text.isNotEmpty()
    val canSend = text.isNotBlank()

    val cornerRadius by animateDpAsState(
        targetValue = if (expanded) 28.dp else 26.dp,
        animationSpec = AppleMotion.snappy<Dp>(),
        label = "composerCorner"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .shadow(
                elevation = if (expanded) 12.dp else 8.dp,
                shape = shape,
                ambientColor = Color(0x1E000000),
                spotColor = Color(0x16000000)
            )
            .appleLiquidGlass(
                backdrop = backdrop,
                config = glassConfig,
                shape = shape
            )
    ) {
        AnimatedContent(
            targetState = expanded,
            transitionSpec = {
                fadeIn(AppleMotion.smooth()) togetherWith fadeOut(AppleMotion.snappy())
            },
            label = "composerMode"
        ) { showExpanded ->
            if (showExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 12.dp, top = 15.dp, bottom = 10.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                        if (text.isEmpty()) {
                            Text("Ask ChatGPT", color = Color(0xFF8E8E93), fontSize = 16.sp)
                        }
                        BasicTextField(
                            value = text,
                            onValueChange = onTextChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .onFocusChanged {
                                    isFocused = it.isFocused
                                    if (it.isFocused) onExpandedChange(true)
                                },
                            textStyle = TextStyle(color = colors.ink, fontSize = 16.sp, lineHeight = 24.sp),
                            cursorBrush = SolidColor(colors.accent),
                            maxLines = 5,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = {
                                if (canSend) {
                                    haptics.confirm()
                                    onSend()
                                }
                            })
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .applePressScale(onClick = {
                                    haptics.tick()
                                    onAttachClick()
                                }),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(GlassIcons.Plus, contentDescription = "Attach", tint = colors.ink, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .applePressScale(onClick = {
                                    haptics.selection()
                                    onModelClick()
                                })
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.ink)) {
                                        append(modelBadgeNumber)
                                    }
                                    append(" ")
                                    withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = colors.secondary)) {
                                        append(modelBadgeName)
                                    }
                                },
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        if (canSend) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent)
                                    .applePressScale(glassBulge = true, onClick = {
                                        haptics.impactMedium()
                                        onSend()
                                    }),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(GlassIcons.SendArrow, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(19.dp))
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .applePressScale(onClick = {
                                        haptics.impactLight()
                                        onMicClick()
                                    }),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(GlassIcons.Mic, contentDescription = "Voice", tint = colors.ink, modifier = Modifier.size(21.dp))
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clickable(role = Role.Button) {
                            haptics.tick()
                            onExpandedChange(true)
                        }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(GlassIcons.Plus, contentDescription = "Attach", tint = colors.ink, modifier = Modifier.size(22.dp))
                    Text("Ask ChatGPT", color = Color(0xFF8E8E93), fontSize = 16.sp)
                    Icon(GlassIcons.Mic, contentDescription = "Voice", tint = colors.ink, modifier = Modifier.size(21.dp))
                }
            }
        }
    }
}
