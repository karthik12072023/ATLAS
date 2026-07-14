package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Memory
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryScreen(
    memories: List<Memory>,
    onAddMemory: (String, String) -> Unit,
    onDeleteMemory: (Long) -> Unit
) {
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var newMemoryContent by remember { mutableStateOf("") }
    var newMemoryCategory by remember { mutableStateOf("Personal Info") }
    val context = LocalContext.current

    val categories = listOf("All", "Personal Info", "Skills", "Goals", "Interests", "General")

    val filteredMemories = if (selectedCategoryFilter == "All") {
        memories
    } else {
        memories.filter { it.category == selectedCategoryFilter }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDeepSlate)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Screen Title
            Text(
                text = "Memory Vault",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite
                ),
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
            )
            Text(
                text = "ATLAS actively extracts and structures key details from your chats.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Category Filter Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    // Small scrollable pill row
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { cat ->
                            val isSelected = selectedCategoryFilter == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) CosmicPrimary else CosmicCardBg)
                                    .clickable { selectedCategoryFilter = cat }
                                    .border(1.dp, if (isSelected) Color.Transparent else CosmicCardBorder, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("filter_pill_$cat")
                            ) {
                                Text(
                                    text = cat,
                                    color = if (isSelected) Color.White else TextMuted,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                    }
                }
            }

            // Memories list
            if (filteredMemories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudQueue,
                            contentDescription = "Empty memory",
                            tint = TextMuted,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No memories found here.",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextWhite, fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Type in chat or tap the '+' button below to add one.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(filteredMemories) { memory ->
                        MemoryItemCard(memory = memory, onDelete = {
                            onDeleteMemory(memory.id)
                            Toast.makeText(context, "Memory deleted", Toast.LENGTH_SHORT).show()
                        })
                    }
                }
            }
        }

        // Floating Add Button
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = CosmicSecondary,
            contentColor = Color.Black,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 100.dp)
                .testTag("add_memory_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Memory")
        }

        // Add Memory Dialogue Modal
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Log Personal Memory", color = TextWhite, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Explicitly log a fact so ATLAS tailors its intelligence.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )

                        // Category Selector
                        Column {
                            Text("Category:", color = TextWhite, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val catOptions = listOf("Personal Info", "Skills", "Goals", "Interests")
                                catOptions.forEach { opt ->
                                    val isSel = newMemoryCategory == opt
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSel) CosmicPrimary else CosmicCardBg)
                                            .border(1.dp, CosmicCardBorder, RoundedCornerShape(8.dp))
                                            .clickable { newMemoryCategory = opt }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = opt.split(" ").first(),
                                            color = if (isSel) Color.White else TextMuted,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Input field
                        OutlinedTextField(
                            value = newMemoryContent,
                            onValueChange = { newMemoryContent = it },
                            placeholder = { Text("Enter detail (e.g., I speak Spanish.)", color = TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedContainerColor = CosmicCardBg,
                                unfocusedContainerColor = CosmicCardBg,
                                focusedBorderColor = CosmicSecondary,
                                unfocusedBorderColor = CosmicCardBorder
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_memory_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newMemoryContent.isNotBlank()) {
                                onAddMemory(newMemoryCategory, newMemoryContent)
                                newMemoryContent = ""
                                showAddDialog = false
                                Toast.makeText(context, "Memory added!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary, contentColor = Color.White),
                        modifier = Modifier.testTag("submit_memory_button")
                    ) {
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel", color = TextMuted)
                    }
                },
                containerColor = CosmicCardBg,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
fun MemoryItemCard(memory: Memory, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CosmicCardBorder, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicCardBg)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val icon = when (memory.category) {
                "Personal Info" -> Icons.Default.Person
                "Skills" -> Icons.Default.Build
                "Goals" -> Icons.Default.Star
                "Interests" -> Icons.Default.ThumbUp
                else -> Icons.Default.Psychology
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CosmicPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = memory.category,
                    tint = CosmicPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = memory.category,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = CosmicSecondary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = memory.content,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextWhite,
                        lineHeight = 20.sp
                    )
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete Memory",
                    tint = TextMuted
                )
            }
        }
    }
}
