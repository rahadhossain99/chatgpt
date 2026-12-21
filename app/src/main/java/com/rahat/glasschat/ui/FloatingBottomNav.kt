package com.rahat.glasschat.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rahat.glasschat.data.BottomTab
import com.rahat.glasschat.motion.AppleMotion
import com.rahat.glasschat.motion.LocalAppleHaptics
import com.rahat.glasschat.motion.applePressScale
import com.rahat.glasschat.optics.LocalAppleColors

@Composable
fun FloatingBottomNav(
    selectedTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppleColors.current
    val haptics = LocalAppleHaptics.current
    val tabs = BottomTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp)
            .height(48.dp)
    ) {
        val tabWidth = maxWidth / tabs.size.toFloat()
        val puckWidth = 64.dp
        val targetOffset = tabWidth * selectedIndex + (tabWidth - puckWidth) / 2f
        val puckOffset by animateDpAsState(
            targetValue = targetOffset,
            animationSpec = AppleMotion.snappy<Dp>(duration = 0.28f, bounce = 0.16f),
            label = "navPuckOffset"
        )

        Box(
            modifier = Modifier
                .offset(x = puckOffset)
                .align(Alignment.CenterStart)
                .width(puckWidth)
                .height(38.dp)
                .clip(CircleShape)
                .background(colors.puck)
        )

        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            tabs.forEach { tab ->
                val isSelected = tab == selectedTab
                val tint = if (isSelected) colors.ink else colors.secondary
                val vector = when (tab) {
                    BottomTab.HOME -> if (isSelected) GlassIcons.HomeFilled else GlassIcons.HomeOutline
                    BottomTab.DOTS -> GlassIcons.DotsCloud
                    BottomTab.MORE -> GlassIcons.GridMore
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .applePressScale(glassBulge = true, onClick = {
                            haptics.selection()
                            onSelectTab(tab)
                        }),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = vector,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
