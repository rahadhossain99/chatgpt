package com.rahat.glasschat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahat.glasschat.data.ChatThread
import com.rahat.glasschat.motion.AppleRubberBandContainer
import com.rahat.glasschat.motion.LocalAppleHaptics
import com.rahat.glasschat.motion.applePressScale
import com.rahat.glasschat.optics.BottomFadeBlur
import com.rahat.glasschat.optics.LocalAppleColors
import com.rahat.glasschat.optics.LocalAppleGlassConfig
import com.rahat.glasschat.optics.TopFadeBlur
import com.rahat.glasschat.optics.appleLiquidGlass
import com.rahat.glasschat.optics.recordBackdrop
import com.rahat.glasschat.optics.rememberLayerBackdropState

@Composable
fun SidebarDrawer(
    threads: List<ChatThread>,
    activeThreadId: String,
    onSelectThread: (ChatThread) -> Unit,
    onNewChat: () -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppleColors.current
    val glassConfig = LocalAppleGlassConfig.current
    val haptics = LocalAppleHaptics.current

    // Dedicated LayerBackdrop for the drawer so Bengali/English chats genuinely blur behind top/bottom chrome!
    val drawerBackdrop = rememberLayerBackdropState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.drawerBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .recordBackdrop(drawerBackdrop)
        ) {
            AppleRubberBandContainer(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 86.dp, bottom = 112.dp, start = 20.dp, end = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    item {
                        DrawerPrimaryRow("Home", GlassIcons.HomeOutline) { haptics.selection() }
                        DrawerPrimaryRow("Dots", GlassIcons.DotsCloud) { haptics.selection() }
                        DrawerPrimaryRow("More", GlassIcons.GridMore) { haptics.selection() }
                        Spacer(modifier = Modifier.height(22.dp))
                        Text(
                            text = "Chats",
                            color = colors.ink,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(threads, key = { it.id }) { thread ->
                        val selected = thread.id == activeThreadId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .clickable {
                                    haptics.tick()
                                    onSelectThread(thread)
                                }
                                .padding(vertical = 11.dp, horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = thread.title,
                                color = if (selected) colors.ink else colors.ink.copy(alpha = 0.85f),
                                fontSize = 16.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                lineHeight = 25.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // True hardware progressive blur at top and bottom of drawer
        TopFadeBlur(
            backdrop = drawerBackdrop,
            modifier = Modifier.align(Alignment.TopCenter),
            height = 84.dp,
            surfaceColor = colors.drawerBackground,
            config = glassConfig
        )

        BottomFadeBlur(
            backdrop = drawerBackdrop,
            modifier = Modifier.align(Alignment.BottomCenter),
            height = 108.dp,
            surfaceColor = colors.drawerBackground,
            config = glassConfig
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        ambientColor = colors.accent.copy(alpha = 0.30f),
                        spotColor = colors.accent.copy(alpha = 0.34f)
                    )
                    .clip(CircleShape)
                    .background(colors.accent)
                    .applePressScale(glassBulge = true, onClick = {
                        haptics.impactMedium()
                        onNewChat()
                    })
                    .padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(GlassIcons.ComposeEdit, contentDescription = "New", tint = Color.White, modifier = Modifier.size(20.dp))
                Text(
                    text = "New",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier
                    .height(48.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        ambientColor = Color(0x1E000000),
                        spotColor = Color(0x14000000)
                    )
                    .appleLiquidGlass(
                        backdrop = drawerBackdrop,
                        config = glassConfig,
                        shape = CircleShape
                    )
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(44.dp)
                        .applePressScale(onClick = {
                            haptics.tick()
                            onSearchClick()
                        }),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(GlassIcons.Search, contentDescription = "Search", tint = colors.ink, modifier = Modifier.size(21.dp))
                }
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(44.dp)
                        .applePressScale(onClick = {
                            haptics.tick()
                            onSettingsClick()
                        }),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(GlassIcons.SettingsGear, contentDescription = "Settings", tint = colors.ink, modifier = Modifier.size(21.dp))
                }
            }
        }
    }
}

@Composable
private fun DrawerPrimaryRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val colors = LocalAppleColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .applePressScale(pressedScale = 0.98f, onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(icon, contentDescription = label, tint = colors.ink, modifier = Modifier.size(22.dp))
        Text(
            text = label,
            color = colors.ink,
            fontSize = 17.sp,
            fontWeight = FontWeight.Normal
        )
    }
}
