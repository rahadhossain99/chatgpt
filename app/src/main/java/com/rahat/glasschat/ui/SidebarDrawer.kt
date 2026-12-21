package com.rahat.glasschat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahat.glasschat.data.ChatThread
import com.rahat.glasschat.motion.LocalAppleHaptics
import com.rahat.glasschat.motion.applePressScale
import com.rahat.glasschat.optics.AppleGlassConfig
import com.rahat.glasschat.optics.BottomFadeBlur
import com.rahat.glasschat.optics.GlassStyle
import com.rahat.glasschat.optics.LayerBackdropState
import com.rahat.glasschat.optics.LocalAppleColors
import com.rahat.glasschat.optics.TopFadeBlur
import com.rahat.glasschat.optics.appleLiquidGlass

@Composable
fun SidebarDrawer(
    threads: List<ChatThread>,
    activeThreadId: String,
    backdrop: LayerBackdropState,
    onSelectThread: (ChatThread) -> Unit,
    onNewChat: () -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppleColors.current
    val haptics = LocalAppleHaptics.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    0.00f to Color(0xFAF8F8FA),
                    0.78f to Color(0xF0FFFFFF),
                    1.00f to Color(0xB8FFFFFF)
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 84.dp, bottom = 104.dp, start = 20.dp, end = 24.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item {
                DrawerPrimaryRow(label = "Home", onClick = { haptics.selection() }) {
                    HomeGlyphIcon(color = colors.ink, filled = false)
                }
                DrawerPrimaryRow(label = "Dots", onClick = { haptics.selection() }) {
                    DotsCloudIcon(color = colors.ink)
                }
                DrawerPrimaryRow(label = "More", onClick = { haptics.selection() }) {
                    GridMoreIcon(color = colors.ink)
                }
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
                        color = if (selected) colors.ink else Color(0xFF222222),
                        fontSize = 16.sp,
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                        lineHeight = 25.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        TopFadeBlur(
            modifier = Modifier.align(Alignment.TopCenter),
            height = 76.dp,
            surfaceColor = Color(0xFFF8F8FA)
        )

        BottomFadeBlur(
            modifier = Modifier.align(Alignment.BottomCenter),
            height = 104.dp,
            surfaceColor = Color(0xFFFFFFFF)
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
                        ambientColor = colors.accent.copy(alpha = 0.28f),
                        spotColor = colors.accent.copy(alpha = 0.32f)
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
                ComposeEditIcon(color = Color.White)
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
                        elevation = 8.dp,
                        shape = CircleShape,
                        ambientColor = Color(0x18000000),
                        spotColor = Color(0x12000000)
                    )
                    .appleLiquidGlass(
                        backdrop = backdrop,
                        config = AppleGlassConfig(style = GlassStyle.LIQUID, blurRadiusDp = 6f),
                        shape = CircleShape,
                        tintColor = Color(0xE8FFFFFF)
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
                    SearchIcon(color = colors.ink)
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
                    SettingsGearIcon(color = colors.ink)
                }
            }
        }
    }
}

@Composable
private fun DrawerPrimaryRow(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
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
        icon()
        Text(
            text = label,
            color = colors.ink,
            fontSize = 17.sp,
            fontWeight = FontWeight.Normal
        )
    }
}
