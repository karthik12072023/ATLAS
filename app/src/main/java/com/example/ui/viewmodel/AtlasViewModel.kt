package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Achievement
import com.example.data.model.ChatMessage
import com.example.data.model.Goal
import com.example.data.model.Memory
import com.example.data.repository.AtlasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AtlasViewModel(private val repository: AtlasRepository) : ViewModel() {

    // --- Database-Backed Reactive Flows ---
    val messages: StateFlow<List<ChatMessage>> = repository.allMessages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val memories: StateFlow<List<Memory>> = repository.allMemories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val goals: StateFlow<List<Goal>> = repository.allGoals
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val achievements: StateFlow<List<Achievement>> = repository.allAchievements
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- UI Local State ---
    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _aiPersonality = MutableStateFlow("Empathetic Guide")
    val aiPersonality: StateFlow<String> = _aiPersonality.asStateFlow()

    init {
        // Create initial greeting and achievement if database is completely empty
        viewModelScope.launch {
            repository.allMessages.collect { list ->
                if (list.isEmpty()) {
                    repository.insertMessage(
                        ChatMessage(
                            role = "model",
                            text = "Welcome to ATLAS! I am your personalized AI companion. I learn about you, remember details from our chats, and help you track your goals. Let's start with a chat: What are you working on today?"
                        )
                    )
                    repository.insertAchievement(
                        Achievement(
                            title = "ATLAS Initialized",
                            description = "Your personal AI companion is ready and running.",
                            category = "System"
                        )
                    )
                }
            }
        }
    }

    fun updatePersonality(newPersonality: String) {
        _aiPersonality.value = newPersonality
    }

    // --- Chat Actions ---
    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        viewModelScope.launch {
            // 1. Insert user message to local DB
            repository.insertMessage(ChatMessage(role = "user", text = text))
            
            // 2. Set loading state
            _isChatLoading.value = true
            
            // 3. Get latest history and memories for augmented generation
            val currentHistory = messages.value
            val currentMemories = memories.value
            
            // 4. Query Gemini
            val reply = repository.generateChatReply(
                userMessage = text,
                recentHistory = currentHistory,
                memories = currentMemories,
                personality = _aiPersonality.value
            )
            
            // 5. Insert AI response to local DB
            repository.insertMessage(ChatMessage(role = "model", text = reply))
            _isChatLoading.value = false
            
            // Increment chat achievement progress or insert an achievement
            if (currentHistory.size == 5) {
                repository.insertAchievement(
                    Achievement(
                        title = "Conversationalist",
                        description = "You have exchanged 5+ messages with ATLAS.",
                        category = "Chat"
                    )
                )
            }

            // 6. Background Memory Extraction Analysis
            launch {
                val extracted = repository.extractMemoryFromChat(text)
                if (extracted != null) {
                    val (category, content) = extracted
                    repository.insertMemory(Memory(category = category, content = content))
                    
                    // Award achievement for unlocking a memory
                    repository.insertAchievement(
                        Achievement(
                            title = "New Memory Locked!",
                            description = "ATLAS learned: '$content'",
                            category = "Memory"
                        )
                    )
                }
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearAllMessages()
            // Add initial welcome back message
            repository.insertMessage(
                ChatMessage(
                    role = "model",
                    text = "History cleared! Fresh start. What should we focus on next?"
                )
            )
        }
    }

    // --- Memory Actions ---
    fun addMemory(category: String, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.insertMemory(Memory(category = category, content = content))
            repository.insertAchievement(
                Achievement(
                    title = "Manual Memory Logged",
                    description = "Logged: '$content'",
                    category = "Memory"
                )
            )
        }
    }

    fun deleteMemory(id: Long) {
        viewModelScope.launch {
            repository.deleteMemoryById(id)
        }
    }

    // --- Goal Actions ---
    fun addGoal(title: String, description: String, category: String, targetValue: Float, dueDate: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val goal = Goal(
                title = title,
                description = description,
                category = category,
                targetValue = targetValue,
                currentValue = 0f,
                dueDate = dueDate
            )
            repository.insertGoal(goal)
            repository.insertAchievement(
                Achievement(
                    title = "Goal Setup: $title",
                    description = "New $category target established.",
                    category = "Goal"
                )
            )
        }
    }

    fun updateGoalProgress(goal: Goal, newValue: Float) {
        viewModelScope.launch {
            val updated = goal.copy(currentValue = newValue.coerceIn(0f, goal.targetValue))
            repository.updateGoal(updated)
            
            // Check for goal completion
            if (updated.currentValue >= updated.targetValue && goal.currentValue < goal.targetValue) {
                repository.insertAchievement(
                    Achievement(
                        title = "Goal Mastered! 🏆",
                        description = "Successfully completed goal: '${goal.title}'",
                        category = "Goal"
                    )
                )
            }
        }
    }

    fun deleteGoal(goal: Goal) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

    fun clearAllAchievements() {
        viewModelScope.launch {
            repository.clearAllAchievements()
        }
    }
}

class AtlasViewModelFactory(private val repository: AtlasRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AtlasViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AtlasViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
