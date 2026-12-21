package com.rahat.glasschat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahat.glasschat.optics.AppleGlassConfig
import com.rahat.glasschat.optics.GlassStyle
import com.rahat.glasschat.optics.LocalAppleColors

@Composable
fun GlassSettingsSheet(
    visible: Boolean,
    config: AppleGlassConfig,
    darkTheme: Boolean,
    onConfigChange: (AppleGlassConfig) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val colors = LocalAppleColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.25f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp)
                .navigationBarsPadding()
                .shadow(24.dp, RoundedCornerShape(32.dp))
                .clip(RoundedCornerShape(32.dp))
                .background(colors.surface)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(horizontal = 22.dp, vertical = 18.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.separator)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Liquid Glass Studio",
                color = colors.ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Glass Style Segmented Pills
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                GlassStyle.entries.forEach { style ->
                    val active = config.style == style
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (active) colors.accent else colors.puck)
                            .clickable { onConfigChange(config.copy(style = style)) }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = style.name.lowercase().replaceFirstChar { it.uppercase() },
                            color = if (active) Color.White else colors.ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Pill Blur: ${config.blurRadiusDp.toInt()} dp", color = colors.ink, fontSize = 14.sp)
            Slider(
                value = config.blurRadiusDp,
                onValueChange = { onConfigChange(config.copy(blurRadiusDp = it)) },
                valueRange = 2f..20f,
                colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent)
            )

            Text("Lens Refraction: ${(config.lensAmountFraction * 100).toInt()}%", color = colors.ink, fontSize = 14.sp)
            Slider(
                value = config.lensAmountFraction,
                onValueChange = { onConfigChange(config.copy(lensAmountFraction = it)) },
                valueRange = 0f..1.4f,
                colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Chromatic Dispersion", color = colors.ink, fontSize = 15.sp)
                Switch(
                    checked = config.chromaticAberration,
                    onCheckedChange = { onConfigChange(config.copy(chromaticAberration = it)) },
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Dark Mode", color = colors.ink, fontSize = 15.sp)
                Switch(
                    checked = darkTheme,
                    onCheckedChange = onDarkThemeChange,
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
                )
            }
        }
    }
}
