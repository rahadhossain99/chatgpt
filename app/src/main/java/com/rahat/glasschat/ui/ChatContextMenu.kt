package com.rahat.glasschat.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahat.glasschat.data.MenuAction
import com.rahat.glasschat.motion.ContextMenuMorphContainer
import com.rahat.glasschat.motion.LocalAppleHaptics
import com.rahat.glasschat.motion.applePressScale
import com.rahat.glasschat.optics.AppleSeparatorThickness
import com.rahat.glasschat.optics.LayerBackdropState
import com.rahat.glasschat.optics.LocalAppleColors
import com.rahat.glasschat.optics.LocalAppleGlassConfig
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
    val glassConfig = LocalAppleGlassConfig.current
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
                .width(244.dp)
                .shadow(
                    elevation = 24.dp,
                    shape = menuShape,
                    ambientColor = Color(0x28000000),
                    spotColor = Color(0x20000000)
                )
                .appleLiquidGlass(
                    backdrop = backdrop,
                    config = glassConfig.copy(blurRadiusDp = (glassConfig.blurRadiusDp + 6f).coerceAtMost(20f)),
                    shape = menuShape,
                    tintOverride = if (colors.isLight) Color(0xBDFFFFFF) else Color(0xB81C1C1E)
                )
                .padding(vertical = 8.dp)
        ) {
            MenuRow(
                action = MenuAction.NEW_CHAT,
                icon = GlassIcons.ComposeEdit,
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
                val iconVector = when (action) {
                    MenuAction.NEW_CHAT -> GlassIcons.ComposeEdit
                    MenuAction.SHARE -> GlassIcons.Share
                    MenuAction.PIN -> GlassIcons.Pin
                    MenuAction.LOCK -> GlassIcons.Lock
                    MenuAction.ADD_TO_PROJECT -> GlassIcons.FolderPlus
                    MenuAction.PLUGINS -> GlassIcons.Plugin
                    MenuAction.UPLOADED_FILES -> GlassIcons.Paperclip
                    MenuAction.FIND_IN_CHAT -> GlassIcons.Search
                    MenuAction.ADD_TO_HOME -> GlassIcons.HomeOutline
                    MenuAction.ARCHIVE -> GlassIcons.Archive
                    MenuAction.DELETE -> GlassIcons.Trash
                }
                MenuRow(
                    action = action,
                    icon = iconVector,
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
    icon: ImageVector,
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
        Icon(
            imageVector = icon,
            contentDescription = action.label,
            tint = textColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = action.label,
            color = textColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        if (action.hasChevron) {
            Icon(
                imageVector = GlassIcons.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF9CA3AF),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
