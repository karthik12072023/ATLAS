package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.AtlasViewModel
import com.example.ui.theme.*

enum class AtlasTab {
    DASHBOARD, CHAT, MEMORIES, GOALS, TIMELINE, SETTINGS
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainScreen(
    viewModel: AtlasViewModel
) {
    var isUserLoggedIn by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf(AtlasTab.DASHBOARD) }

    // Observe State Flows from ViewModel
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val aiPersonality by viewModel.aiPersonality.collectAsStateWithLifecycle()

    if (!isUserLoggedIn) {
        OnboardingScreen(
            onLoginSuccess = { isUserLoggedIn = true }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = CosmicDeepSlate,
            bottomBar = {
                // Sleek, floating modern Material 3 Navigation Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding() // Safely offsets system navigation bar gesture pill
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    NavigationBar(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(1.dp, CosmicCardBorder, RoundedCornerShape(24.dp))
                            .testTag("bottom_nav_bar"),
                        containerColor = CosmicCardBg.copy(alpha = 0.95f),
                        tonalElevation = 8.dp
                    ) {
                        // Tab 1: Dashboard
                        NavigationBarItem(
                            selected = currentTab == AtlasTab.DASHBOARD,
                            onClick = { currentTab = AtlasTab.DASHBOARD },
                            icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                            label = { Text("Home", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CosmicSecondary,
                                selectedTextColor = CosmicSecondary,
                                indicatorColor = CosmicPrimary.copy(alpha = 0.25f),
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            ),
                            modifier = Modifier.testTag("nav_dashboard")
                        )

                        // Tab 2: Chat
                        NavigationBarItem(
                            selected = currentTab == AtlasTab.CHAT,
                            onClick = { currentTab = AtlasTab.CHAT },
                            icon = { Icon(Icons.Default.ChatBubble, contentDescription = "Chat") },
                            label = { Text("Chat", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CosmicSecondary,
                                selectedTextColor = CosmicSecondary,
                                indicatorColor = CosmicPrimary.copy(alpha = 0.25f),
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            ),
                            modifier = Modifier.testTag("nav_chat")
                        )

                        // Tab 3: Memories
                        NavigationBarItem(
                            selected = currentTab == AtlasTab.MEMORIES,
                            onClick = { currentTab = AtlasTab.MEMORIES },
                            icon = { Icon(Icons.Default.Psychology, contentDescription = "Memory Vault") },
                            label = { Text("Vault", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CosmicSecondary,
                                selectedTextColor = CosmicSecondary,
                                indicatorColor = CosmicPrimary.copy(alpha = 0.25f),
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            ),
                            modifier = Modifier.testTag("nav_memories")
                        )

                        // Tab 4: Goals
                        NavigationBarItem(
                            selected = currentTab == AtlasTab.GOALS,
                            onClick = { currentTab = AtlasTab.GOALS },
                            icon = { Icon(Icons.Default.Flag, contentDescription = "Goals") },
                            label = { Text("Goals", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CosmicSecondary,
                                selectedTextColor = CosmicSecondary,
                                indicatorColor = CosmicPrimary.copy(alpha = 0.25f),
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            ),
                            modifier = Modifier.testTag("nav_goals")
                        )

                        // Tab 5: Timeline
                        NavigationBarItem(
                            selected = currentTab == AtlasTab.TIMELINE,
                            onClick = { currentTab = AtlasTab.TIMELINE },
                            icon = { Icon(Icons.Default.Timeline, contentDescription = "Timeline") },
                            label = { Text("Timeline", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CosmicSecondary,
                                selectedTextColor = CosmicSecondary,
                                indicatorColor = CosmicPrimary.copy(alpha = 0.25f),
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            ),
                            modifier = Modifier.testTag("nav_timeline")
                        )

                        // Tab 6: Settings
                        NavigationBarItem(
                            selected = currentTab == AtlasTab.SETTINGS,
                            onClick = { currentTab = AtlasTab.SETTINGS },
                            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                            label = { Text("Settings", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CosmicSecondary,
                                selectedTextColor = CosmicSecondary,
                                indicatorColor = CosmicPrimary.copy(alpha = 0.25f),
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            ),
                            modifier = Modifier.testTag("nav_settings")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .windowInsetsPadding(WindowInsets.statusBars) // Avoid status-bar / camera notch overlap
            ) {
                // Clean fade animation on tab switches
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        fadeIn() with fadeOut()
                    },
                    label = "tabSwitch"
                ) { targetTab ->
                    when (targetTab) {
                        AtlasTab.DASHBOARD -> {
                            DashboardScreen(
                                goals = goals,
                                memories = memories,
                                onNavigateToChat = { currentTab = AtlasTab.CHAT },
                                onNavigateToGoals = { currentTab = AtlasTab.GOALS },
                                onNavigateToMemories = { currentTab = AtlasTab.MEMORIES }
                            )
                        }
                        AtlasTab.CHAT -> {
                            ChatScreen(
                                messages = messages,
                                isLoading = isChatLoading,
                                onSendMessage = { viewModel.sendMessage(it) },
                                onClearChat = { viewModel.clearChatHistory() },
                                personality = aiPersonality
                            )
                        }
                        AtlasTab.MEMORIES -> {
                            MemoryScreen(
                                memories = memories,
                                onAddMemory = { cat, content -> viewModel.addMemory(cat, content) },
                                onDeleteMemory = { viewModel.deleteMemory(it) }
                            )
                        }
                        AtlasTab.GOALS -> {
                            GoalScreen(
                                goals = goals,
                                onAddGoal = { title, desc, cat, target, due -> viewModel.addGoal(title, desc, cat, target, due) },
                                onUpdateProgress = { goal, value -> viewModel.updateGoalProgress(goal, value) },
                                onDeleteGoal = { viewModel.deleteGoal(it) }
                            )
                        }
                        AtlasTab.TIMELINE -> {
                            TimelineScreen(
                                achievements = achievements
                            )
                        }
                        AtlasTab.SETTINGS -> {
                            SettingsScreen(
                                currentPersonality = aiPersonality,
                                onPersonalityChange = { viewModel.updatePersonality(it) },
                                memories = memories,
                                onClearChatHistory = { viewModel.clearChatHistory() },
                                onClearAchievements = { viewModel.clearAllAchievements() }
                            )
                        }
                    }
                }
            }
        }
    }
}
