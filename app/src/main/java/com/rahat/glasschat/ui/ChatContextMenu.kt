package com.rahat.glasschat.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahat.glasschat.data.MenuAction
import com.rahat.glasschat.motion.ContextMenuMorphContainer
import com.rahat.glasschat.motion.LocalAppleHaptics
import com.rahat.glasschat.motion.applePressScale
import com.rahat.glasschat.optics.AppleGlassConfig
import com.rahat.glasschat.optics.AppleSeparatorThickness
import com.rahat.glasschat.optics.GlassStyle
import com.rahat.glasschat.optics.LayerBackdropState
import com.rahat.glasschat.optics.LocalAppleColors
import com.rahat.glasschat.optics.appleLiquidGlass

@Composable
fun ChatContextMenu(
    visible: Boolean,
    chatTitle: String,
    backdrop: LayerBackdropState,
    onDismiss: () -> Unit,
    onActionClick: (MenuAction) -> Unit
) {
    val colors = LocalAppleColors.current
    val haptics = LocalAppleHaptics.current
    val menuShape = RoundedCornerShape(24.dp)

    ContextMenuMorphContainer(
        visible = visible,
        onDismiss = onDismiss,
        alignment = Alignment.TopEnd
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 8.dp, end = 14.dp)
                .width(236.dp)
                .shadow(
                    elevation = 22.dp,
                    shape = menuShape,
                    ambientColor = Color(0x22000000),
                    spotColor = Color(0x1C000000)
                )
                .appleLiquidGlass(
                    backdrop = backdrop,
                    config = AppleGlassConfig(style = GlassStyle.LIQUID, blurRadiusDp = 12f),
                    shape = menuShape,
                    tintColor = Color(0xF5FFFFFF)
                )
                .padding(vertical = 8.dp)
        ) {
            MenuRow(
                action = MenuAction.NEW_CHAT,
                iconKind = "edit",
                textColor = colors.ink,
                onClick = {
                    haptics.impactLight()
                    onActionClick(MenuAction.NEW_CHAT)
                    onDismiss()
                }
            )
            HorizontalDivider(
                thickness = AppleSeparatorThickness,
                color = colors.separator,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            Text(
                text = chatTitle,
                color = colors.secondary,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
            )
            MenuAction.entries.drop(1).forEach { action ->
                val color = if (action.isDestructive) colors.destructive else colors.ink
                val iconKind = when (action) {
                    MenuAction.SHARE -> "share"
                    MenuAction.DELETE -> "trash"
                    else -> "dot"
                }
                MenuRow(
                    action = action,
                    iconKind = iconKind,
                    textColor = color,
                    onClick = {
                        if (action.isDestructive) haptics.reject() else haptics.tick()
                        onActionClick(action)
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
private fun MenuRow(
    action: MenuAction,
    iconKind: String,
    textColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .applePressScale(pressedScale = 0.98f, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconKind == "edit") {
            ComposeEditIcon(color = textColor)
        } else {
            SmallActionIcon(kind = iconKind, color = textColor)
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = action.label,
            color = textColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        if (action.hasChevron) {
            SmallActionIcon(kind = "chevron", color = Color(0xFF9CA3AF))
        }
    }
}
