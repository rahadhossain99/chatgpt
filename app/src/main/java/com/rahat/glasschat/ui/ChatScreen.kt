package com.rahat.glasschat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahat.glasschat.data.BottomTab
import com.rahat.glasschat.data.ChatMessage
import com.rahat.glasschat.data.ChatThread
import com.rahat.glasschat.motion.AppleRubberBandContainer
import com.rahat.glasschat.motion.LocalAppleHaptics
import com.rahat.glasschat.motion.applePressScale
import com.rahat.glasschat.motion.messageEntrance
import com.rahat.glasschat.optics.BottomFadeBlur
import com.rahat.glasschat.optics.LayerBackdropState
import com.rahat.glasschat.optics.LocalAppleColors
import com.rahat.glasschat.optics.LocalAppleGlassConfig
import com.rahat.glasschat.optics.TopFadeBlur
import com.rahat.glasschat.optics.appleLiquidGlass
import com.rahat.glasschat.optics.recordBackdrop

@Composable
fun ChatScreen(
    thread: ChatThread,
    composerText: String,
    composerExpanded: Boolean,
    selectedTab: BottomTab,
    backdrop: LayerBackdropState,
    onComposerTextChange: (String) -> Unit,
    onComposerExpandedChange: (Boolean) -> Unit,
    onSendMessage: () -> Unit,
    onMenuClick: () -> Unit,
    onMoreClick: () -> Unit,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppleColors.current
    val glassConfig = LocalAppleGlassConfig.current
    val haptics = LocalAppleHaptics.current
    val listState = rememberLazyListState()

    LaunchedEffect(thread.messages.size) {
        if (thread.messages.isNotEmpty()) {
            listState.animateScrollToItem(thread.messages.lastIndex)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Content layer recorded live into the shared LayerBackdrop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .recordBackdrop(backdrop)
        ) {
            AppleRubberBandContainer(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = 108.dp,
                        bottom = 176.dp,
                        start = 18.dp,
                        end = 18.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(thread.messages, key = { it.id }) { msg ->
                        MessageItem(
                            message = msg,
                            modifier = Modifier.messageEntrance(key = msg.id)
                        )
                    }
                }
            }
        }

        // True hardware progressive blur strips at top and bottom
        TopFadeBlur(
            backdrop = backdrop,
            modifier = Modifier.align(Alignment.TopCenter),
            height = 98.dp,
            surfaceColor = colors.background,
            config = glassConfig
        )

        BottomFadeBlur(
            backdrop = backdrop,
            modifier = Modifier.align(Alignment.BottomCenter),
            height = 128.dp,
            surfaceColor = colors.background,
            config = glassConfig
        )

        // Floating top controls: left (=) pill and right (voice | ⋮) capsule
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        ambientColor = Color(0x1C000000),
                        spotColor = Color(0x14000000)
                    )
                    .appleLiquidGlass(
                        backdrop = backdrop,
                        config = glassConfig,
                        shape = CircleShape
                    )
                    .applePressScale(glassBulge = true, onClick = {
                        haptics.impactLight()
                        onMenuClick()
                    }),
                contentAlignment = Alignment.Center
            ) {
                Icon(GlassIcons.MenuStaggered, contentDescription = "Menu", tint = colors.ink, modifier = Modifier.size(22.dp))
            }

            Row(
                modifier = Modifier
                    .height(46.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        ambientColor = Color(0x1C000000),
                        spotColor = Color(0x14000000)
                    )
                    .appleLiquidGlass(
                        backdrop = backdrop,
                        config = glassConfig,
                        shape = CircleShape
                    )
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(42.dp)
                        .applePressScale(onClick = { haptics.impactLight() }),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(GlassIcons.VoiceWave, contentDescription = "Voice", tint = colors.ink, modifier = Modifier.size(21.dp))
                }
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(40.dp)
                        .applePressScale(onClick = {
                            haptics.tick()
                            onMoreClick()
                        }),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(GlassIcons.MoreVert, contentDescription = "More", tint = colors.ink, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Bottom floating Composer + Bottom Navigation Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ComposerBar(
                text = composerText,
                onTextChange = onComposerTextChange,
                onSend = onSendMessage,
                onAttachClick = { haptics.tick() },
                onMicClick = { haptics.impactLight() },
                onModelClick = { haptics.selection() },
                isExpanded = composerExpanded,
                onExpandedChange = onComposerExpandedChange,
                backdrop = backdrop
            )
            if (!composerExpanded && composerText.isEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                FloatingBottomNav(
                    selectedTab = selectedTab,
                    onSelectTab = onSelectTab
                )
            }
        }
    }
}

@Composable
private fun MessageItem(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppleColors.current
    val haptics = LocalAppleHaptics.current
    var liked by remember(message.id) { mutableStateOf(false) }
    var disliked by remember(message.id) { mutableStateOf(false) }

    if (message.isUser) {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.userBubble)
                    .padding(horizontal = 16.dp, vertical = 11.dp)
            ) {
                Text(
                    text = message.text,
                    color = colors.ink,
                    fontSize = 16.sp,
                    lineHeight = 24.sp
                )
            }
        }
    } else {
        Column(modifier = modifier.fillMaxWidth()) {
            Text(
                text = message.text,
                color = colors.ink,
                fontSize = 16.sp,
                lineHeight = 25.5.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = GlassIcons.Copy,
                    contentDescription = "Copy",
                    tint = colors.secondary,
                    modifier = Modifier.size(18.dp).applePressScale(onClick = { haptics.confirm() })
                )
                Icon(
                    imageVector = GlassIcons.ThumbUp,
                    contentDescription = "Like",
                    tint = if (liked) colors.accent else colors.secondary,
                    modifier = Modifier.size(18.dp).applePressScale(onClick = {
                        haptics.tick()
                        liked = !liked
                        if (liked) disliked = false
                    })
                )
                Icon(
                    imageVector = GlassIcons.ThumbDown,
                    contentDescription = "Dislike",
                    tint = if (disliked) colors.destructive else colors.secondary,
                    modifier = Modifier.size(18.dp).applePressScale(onClick = {
                        haptics.tick()
                        disliked = !disliked
                        if (disliked) liked = false
                    })
                )
                Icon(
                    imageVector = GlassIcons.Speaker,
                    contentDescription = "Read aloud",
                    tint = colors.secondary,
                    modifier = Modifier.size(18.dp).applePressScale(onClick = { haptics.tick() })
                )
                Icon(
                    imageVector = GlassIcons.Share,
                    contentDescription = "Share",
                    tint = colors.secondary,
                    modifier = Modifier.size(18.dp).applePressScale(onClick = { haptics.tick() })
                )
                Icon(
                    imageVector = GlassIcons.MoreVert,
                    contentDescription = "More",
                    tint = colors.secondary,
                    modifier = Modifier.size(18.dp).applePressScale(onClick = { haptics.tick() })
                )
            }
        }
    }
}
