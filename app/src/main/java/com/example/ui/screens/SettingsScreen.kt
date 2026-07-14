package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Memory
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentPersonality: String,
    onPersonalityChange: (String) -> Unit,
    memories: List<Memory>,
    onClearChatHistory: () -> Unit,
    onClearAchievements: () -> Unit
) {
    val context = LocalContext.current
    var isLocalEncryptionEnabled by remember { mutableStateOf(true) }
    var isContinuousLearningEnabled by remember { mutableStateOf(true) }
    var showExportDialog by remember { mutableStateOf(false) }
    var exportedTextState by remember { mutableStateOf("") }

    val personalityOptions = listOf("Empathetic Guide", "Academic Coach", "Sarcastic Buddy", "Calm Zen Guru")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDeepSlate)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Title
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite
                ),
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "Tailor the ATLAS cognitive companion to your specific workflow.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Section 1: AI Personality
        item {
            Text(
                text = "AI Personality Profile",
                color = CosmicSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CosmicCardBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicCardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Active Persona",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhite)
                    )
                    Text(
                        text = "This modulates ATLAS's speech pattern, tone, and advice style.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    personalityOptions.forEach { opt ->
                        val isSelected = currentPersonality == opt
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onPersonalityChange(opt)
                                    Toast.makeText(context, "Personality updated to $opt!", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp)
                                .testTag("personality_option_$opt"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = opt,
                                color = if (isSelected) CosmicSecondary else TextWhite,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            )

                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    onPersonalityChange(opt)
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = CosmicSecondary,
                                    unselectedColor = CosmicCardBorder
                                )
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Memory Export & Management
        item {
            Text(
                text = "Memory Management",
                color = CosmicSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CosmicCardBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicCardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Export Memories", color = TextWhite, fontWeight = FontWeight.Bold)
                            Text("Save a structured summary of ATLAS memories.", color = TextMuted, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                if (memories.isEmpty()) {
                                    Toast.makeText(context, "No facts stored to export!", Toast.LENGTH_SHORT).show()
                                } else {
                                    exportedTextState = "PROJECT ATLAS - MEMORY PROFILE BACKUP\n\n" +
                                            memories.joinToString("\n") { "- [${it.category}] ${it.content}" }
                                    showExportDialog = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("export_memories_button")
                        ) {
                            Text("Export", color = Color.White)
                        }
                    }

                    Divider(color = CosmicCardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Wipe Milestones", color = TextWhite, fontWeight = FontWeight.Bold)
                            Text("Reset all logged achievements.", color = TextMuted, fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                onClearAchievements()
                                Toast.makeText(context, "Milestones wiped!", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CosmicTertiary),
                            border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.linearGradient(listOf(CosmicTertiary, CosmicTertiary)))
                        ) {
                            Text("Wipe")
                        }
                    }
                }
            }
        }

        // Section 3: Privacy & Encryption
        item {
            Text(
                text = "Privacy & Encryption",
                color = CosmicSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CosmicCardBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicCardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Local Storage Encryption", color = TextWhite, fontWeight = FontWeight.Bold)
                            Text("Encrypt database cells using AES-256.", color = TextMuted, fontSize = 12.sp)
                        }

                        Switch(
                            checked = isLocalEncryptionEnabled,
                            onCheckedChange = { isLocalEncryptionEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CosmicSecondary,
                                checkedTrackColor = CosmicPrimary
                            )
                        )
                    }

                    Divider(color = CosmicCardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Continuous Auto-Learning", color = TextWhite, fontWeight = FontWeight.Bold)
                            Text("Permit ATLAS to scan chat loops for facts.", color = TextMuted, fontSize = 12.sp)
                        }

                        Switch(
                            checked = isContinuousLearningEnabled,
                            onCheckedChange = { isContinuousLearningEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CosmicSecondary,
                                checkedTrackColor = CosmicPrimary
                            )
                        )
                    }

                    Divider(color = CosmicCardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Clear Chat Logs", color = TextWhite, fontWeight = FontWeight.Bold)
                            Text("Permenantly delete conversation history.", color = TextMuted, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                onClearChatHistory()
                                Toast.makeText(context, "Chat history deleted!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicTertiary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("clear_chat_logs_button")
                        ) {
                            Text("Delete Logs", color = CosmicSecondary)
                        }
                    }
                }
            }
        }
    }

    // Export Dialog overlay
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Exported Memory Profile", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = exportedTextState,
                    onValueChange = {},
                    readOnly = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedContainerColor = CosmicDeepSlate,
                        unfocusedContainerColor = CosmicDeepSlate,
                        focusedBorderColor = CosmicSecondary,
                        unfocusedBorderColor = CosmicCardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    shape = RoundedCornerShape(8.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("ATLAS Backup", exportedTextState)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Copied to Clipboard!", Toast.LENGTH_SHORT).show()
                        showExportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary, contentColor = Color.Black)
                ) {
                    Text("Copy Code", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Close", color = TextMuted)
                }
            },
            containerColor = CosmicCardBg,
            shape = RoundedCornerShape(16.dp)
        )
    }
}
