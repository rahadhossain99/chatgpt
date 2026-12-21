package com.rahat.glasschat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.rahat.glasschat.data.BottomTab
import com.rahat.glasschat.data.ChatMessage
import com.rahat.glasschat.data.ChatThread
import com.rahat.glasschat.data.MenuAction
import com.rahat.glasschat.data.OfflineResponder
import com.rahat.glasschat.data.SampleChatRepository
import com.rahat.glasschat.motion.LocalAppleHaptics
import com.rahat.glasschat.motion.liquidDrawerGestures
import com.rahat.glasschat.motion.rememberAppleHaptics
import com.rahat.glasschat.motion.rememberLiquidDrawerState
import com.rahat.glasschat.optics.AppleGlassConfig
import com.rahat.glasschat.optics.GlassChatTheme
import com.rahat.glasschat.optics.rememberLayerBackdropState
import com.rahat.glasschat.ui.ChatContextMenu
import com.rahat.glasschat.ui.ChatScreen
import com.rahat.glasschat.ui.GlassSettingsSheet
import com.rahat.glasschat.ui.SidebarDrawer
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var darkTheme by remember { mutableStateOf(false) }
            var glassConfig by remember { mutableStateOf(AppleGlassConfig()) }

            GlassChatTheme(darkTheme = darkTheme, glassConfig = glassConfig) {
                val haptics = rememberAppleHaptics()
                val chatBackdrop = rememberLayerBackdropState()
                val drawerState = rememberLiquidDrawerState()
                val density = LocalDensity.current
                val screenWidthPx = with(density) {
                    LocalConfiguration.current.screenWidthDp.dp.toPx().coerceAtLeast(1f)
                }
                val drawerWidthPx = screenWidthPx * 0.85f
                val thresholdVelocityPx = with(density) { 500.dp.toPx() }

                val threads = remember {
                    mutableStateListOf<ChatThread>().apply {
                        addAll(SampleChatRepository.initialThreads())
                    }
                }
                var activeThreadId by remember { mutableStateOf(threads.first().id) }
                var composerText by remember { mutableStateOf("") }
                var composerExpanded by remember { mutableStateOf(false) }
                var selectedTab by remember { mutableStateOf(BottomTab.HOME) }
                var showContextMenu by remember { mutableStateOf(false) }
                var showGlassSettings by remember { mutableStateOf(false) }

                val activeThread = threads.find { it.id == activeThreadId } ?: threads.first()

                fun createNewChat() {
                    val newThread = ChatThread(
                        id = UUID.randomUUID().toString(),
                        title = "New conversation",
                        preview = "হেই! আজ কী নিয়ে কথা বলবে?",
                        messages = listOf(
                            ChatMessage(
                                text = "হেই! \uD83D\uDC4B কেমন আছো? আজ কী নিয়ে কথা বলবে? \uD83D\uDE0A",
                                isUser = false
                            )
                        )
                    )
                    threads.add(0, newThread)
                    activeThreadId = newThread.id
                    composerText = ""
                    drawerState.close()
                }

                fun sendMessage() {
                    val trimmed = composerText.trim()
                    if (trimmed.isEmpty()) return
                    val idx = threads.indexOfFirst { it.id == activeThread.id }
                    if (idx >= 0) {
                        val userMsg = ChatMessage(text = trimmed, isUser = true)
                        val replyMsg = ChatMessage(
                            text = OfflineResponder.generateReply(trimmed),
                            isUser = false
                        )
                        threads[idx] = threads[idx].copy(
                            messages = threads[idx].messages + userMsg + replyMsg,
                            preview = replyMsg.text
                        )
                    }
                    composerText = ""
                    composerExpanded = false
                }

                CompositionLocalProvider(LocalAppleHaptics provides haptics) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (darkTheme) Color(0xFF121215) else Color(0xFFFAFAFC))
                            .liquidDrawerGestures(
                                drawerState = drawerState,
                                drawerWidthPx = drawerWidthPx,
                                thresholdVelocityPx = thresholdVelocityPx,
                                onSnapFeedback = { haptics.impactMedium() }
                            )
                    ) {
                        // Slide-out sidebar drawer with its own live hardware blur backdrop
                        if (drawerState.progress > 0.005f) {
                            SidebarDrawer(
                                threads = threads,
                                activeThreadId = activeThread.id,
                                onSelectThread = { chosen ->
                                    activeThreadId = chosen.id
                                    drawerState.close()
                                },
                                onNewChat = { createNewChat() },
                                onSearchClick = { haptics.tick() },
                                onSettingsClick = { showGlassSettings = true },
                                modifier = Modifier.graphicsLayer {
                                    alpha = drawerState.progress.coerceIn(0f, 1f)
                                    translationX = -drawerWidthPx * 0.14f * (1f - drawerState.progress)
                                }
                            )
                        }

                        // Main foreground chat surface with parallax depth morph
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val p = drawerState.progress
                                    translationX = drawerWidthPx * p
                                    scaleX = drawerState.backgroundScale
                                    scaleY = drawerState.backgroundScale
                                    shadowElevation = 28f * p
                                }
                                .clip(RoundedCornerShape(drawerState.backgroundCornerRadius))
                        ) {
                            ChatScreen(
                                thread = activeThread,
                                composerText = composerText,
                                composerExpanded = composerExpanded,
                                selectedTab = selectedTab,
                                backdrop = chatBackdrop,
                                onComposerTextChange = { composerText = it },
                                onComposerExpandedChange = { composerExpanded = it },
                                onSendMessage = { sendMessage() },
                                onMenuClick = { drawerState.toggle() },
                                onMoreClick = { showContextMenu = true },
                                onSelectTab = { selectedTab = it }
                            )

                            if (drawerState.progress > 0.05f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.08f * drawerState.progress))
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = { drawerState.close() }
                                        )
                                )
                            }
                        }

                        // Top-right floating Liquid Glass context menu popup
                        ChatContextMenu(
                            visible = showContextMenu,
                            chatTitle = activeThread.title,
                            backdrop = chatBackdrop,
                            onDismiss = { showContextMenu = false },
                            onActionClick = { action ->
                                when (action) {
                                    MenuAction.NEW_CHAT -> createNewChat()
                                    MenuAction.DELETE -> {
                                        if (threads.size > 1) {
                                            threads.removeAll { it.id == activeThread.id }
                                            activeThreadId = threads.first().id
                                        }
                                    }
                                    else -> haptics.confirm()
                                }
                            }
                        )

                        // Live Liquid Glass Studio bottom sheet
                        GlassSettingsSheet(
                            visible = showGlassSettings,
                            config = glassConfig,
                            darkTheme = darkTheme,
                            onConfigChange = { glassConfig = it },
                            onDarkThemeChange = { darkTheme = it },
                            onDismiss = { showGlassSettings = false }
                        )
                    }
                }
            }
        }
    }
}
