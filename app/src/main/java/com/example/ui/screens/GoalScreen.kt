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
import com.example.data.model.Goal
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalScreen(
    goals: List<Goal>,
    onAddGoal: (String, String, String, Float, String) -> Unit,
    onUpdateProgress: (Goal, Float) -> Unit,
    onDeleteGoal: (Goal) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Learning") }
    var targetValue by remember { mutableStateOf("100") }
    var dueDate by remember { mutableStateOf("") }
    val context = LocalContext.current

    val categories = listOf("Learning", "Health", "Career", "Personal", "Other")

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
            // Header
            Text(
                text = "Goal Tracker",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite
                ),
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
            )
            Text(
                text = "Set objectives, log progress, and ATLAS will encourage your development.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Goals list
            if (goals.isEmpty()) {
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
                            imageVector = Icons.Default.Flag,
                            contentDescription = "Empty goals",
                            tint = TextMuted,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No goals declared yet.",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextWhite, fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap the '+' button below to define your first milestone goal!",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(goals) { goal ->
                        InteractiveGoalCard(
                            goal = goal,
                            onUpdateProgress = onUpdateProgress,
                            onDelete = {
                                onDeleteGoal(goal)
                                Toast.makeText(context, "Goal deleted", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = CosmicSecondary,
            contentColor = Color.Black,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 100.dp)
                .testTag("add_goal_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Goal")
        }

        // Add Goal Modal Dialogue
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Establish New Goal", color = TextWhite, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Goal Title", color = TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedBorderColor = CosmicSecondary,
                                unfocusedBorderColor = CosmicCardBorder,
                                focusedContainerColor = CosmicCardBg,
                                unfocusedContainerColor = CosmicCardBg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("goal_title_input")
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Short Description", color = TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedBorderColor = CosmicSecondary,
                                unfocusedBorderColor = CosmicCardBorder,
                                focusedContainerColor = CosmicCardBg,
                                unfocusedContainerColor = CosmicCardBg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("goal_desc_input")
                        )

                        // Category Pills inside modal
                        Column {
                            Text("Category:", color = TextWhite, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                categories.take(4).forEach { opt ->
                                    val isSel = category == opt
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSel) CosmicPrimary else CosmicCardBg)
                                            .border(1.dp, CosmicCardBorder, RoundedCornerShape(8.dp))
                                            .clickable { category = opt }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = opt,
                                            color = if (isSel) Color.White else TextMuted,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = targetValue,
                                onValueChange = { targetValue = it },
                                label = { Text("Target Units", color = TextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite,
                                    focusedBorderColor = CosmicSecondary,
                                    unfocusedBorderColor = CosmicCardBorder,
                                    focusedContainerColor = CosmicCardBg,
                                    unfocusedContainerColor = CosmicCardBg
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("goal_target_input")
                            )

                            OutlinedTextField(
                                value = dueDate,
                                onValueChange = { dueDate = it },
                                label = { Text("Due Date", color = TextMuted) },
                                placeholder = { Text("e.g. Sept 1", color = TextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite,
                                    focusedBorderColor = CosmicSecondary,
                                    unfocusedBorderColor = CosmicCardBorder,
                                    focusedContainerColor = CosmicCardBg,
                                    unfocusedContainerColor = CosmicCardBg
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("goal_due_input")
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val maxVal = targetValue.toFloatOrNull() ?: 100f
                            if (title.isNotBlank()) {
                                onAddGoal(title, description, category, maxVal, dueDate)
                                title = ""
                                description = ""
                                dueDate = ""
                                targetValue = "100"
                                showAddDialog = false
                                Toast.makeText(context, "Goal added!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary, contentColor = Color.Black),
                        modifier = Modifier.testTag("submit_goal_button")
                    ) {
                        Text("Create", fontWeight = FontWeight.Bold)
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
fun InteractiveGoalCard(
    goal: Goal,
    onUpdateProgress: (Goal, Float) -> Unit,
    onDelete: () -> Unit
) {
    val fraction = (goal.currentValue / goal.targetValue).coerceIn(0f, 1f)
    val isCompleted = fraction >= 1.0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CosmicCardBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicCardBg)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Goal Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = goal.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isCompleted) Color(0xFF4CAF50) else TextWhite
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = goal.description,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CosmicSecondary.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = goal.category,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = CosmicSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Goal",
                            tint = TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Progress Slider and stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Progress: ${goal.currentValue.toInt()} / ${goal.targetValue.toInt()}",
                    color = TextWhite,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )

                if (goal.dueDate.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Calendar",
                            tint = CosmicTertiary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = goal.dueDate,
                            color = CosmicTertiary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Slider / Progress Changer
            Slider(
                value = goal.currentValue,
                onValueChange = { onUpdateProgress(goal, it) },
                valueRange = 0f..goal.targetValue,
                colors = SliderDefaults.colors(
                    activeTrackColor = CosmicSecondary,
                    inactiveTrackColor = CosmicCardBorder,
                    thumbColor = CosmicSecondary
                ),
                modifier = Modifier.testTag("goal_slider_${goal.id}")
            )

            // Direct Increment/Decrement buttons for quick manual logging
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { onUpdateProgress(goal, goal.currentValue - 10f) },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = CosmicCardBorder),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                    ) {
                        Text("-10", color = TextWhite)
                    }

                    FilledTonalButton(
                        onClick = { onUpdateProgress(goal, goal.currentValue + 10f) },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = CosmicCardBorder),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                    ) {
                        Text("+10", color = TextWhite)
                    }
                }

                if (isCompleted) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Completed",
                            tint = Color.Green,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Accomplished!",
                            color = Color.Green,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
