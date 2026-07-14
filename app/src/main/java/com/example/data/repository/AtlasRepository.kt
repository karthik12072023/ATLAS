package com.example.data.repository

import com.example.BuildConfig
import com.example.data.local.AtlasDao
import com.example.data.model.Achievement
import com.example.data.model.ChatMessage
import com.example.data.model.Goal
import com.example.data.model.Memory
import com.example.data.remote.GeminiContent
import com.example.data.remote.GeminiPart
import com.example.data.remote.GeminiRequest
import com.example.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.Locale

class AtlasRepository(private val atlasDao: AtlasDao) {

    // --- Flows from local Room Database ---
    val allMessages: Flow<List<ChatMessage>> = atlasDao.getAllMessages()
    val allMemories: Flow<List<Memory>> = atlasDao.getAllMemories()
    val allGoals: Flow<List<Goal>> = atlasDao.getAllGoals()
    val allAchievements: Flow<List<Achievement>> = atlasDao.getAllAchievements()

    // --- Database Operations ---
    suspend fun insertMessage(message: ChatMessage): Long {
        return atlasDao.insertMessage(message)
    }

    suspend fun clearAllMessages() {
        atlasDao.clearAllMessages()
    }

    suspend fun insertMemory(memory: Memory): Long {
        return atlasDao.insertMemory(memory)
    }

    suspend fun updateMemory(memory: Memory) {
        atlasDao.updateMemory(memory)
    }

    suspend fun deleteMemory(memory: Memory) {
        atlasDao.deleteMemory(memory)
    }

    suspend fun deleteMemoryById(id: Long) {
        atlasDao.deleteMemoryById(id)
    }

    suspend fun insertGoal(goal: Goal): Long {
        return atlasDao.insertGoal(goal)
    }

    suspend fun updateGoal(goal: Goal) {
        atlasDao.updateGoal(goal)
    }

    suspend fun deleteGoal(goal: Goal) {
        atlasDao.deleteGoal(goal)
    }

    suspend fun insertAchievement(achievement: Achievement): Long {
        return atlasDao.insertAchievement(achievement)
    }

    suspend fun clearAllAchievements() {
        atlasDao.clearAllAchievements()
    }

    // --- Gemini API Helpers ---

    /**
     * Generates a conversational reply from ATLAS, augmented by existing memories.
     */
    suspend fun generateChatReply(
        userMessage: String,
        recentHistory: List<ChatMessage>,
        memories: List<Memory>,
        personality: String = "Friendly and Encouraging"
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Hi there! I am ATLAS, your AI companion. (Note: Please set a valid Gemini API Key in the Secrets panel of AI Studio to experience smart chats!)"
        }

        // Build context from user's memories
        val memoryContext = if (memories.isEmpty()) {
            "You do not have any saved memories about this user yet."
        } else {
            "Here is what you remember about the user (use these facts to personalize your answer):\n" +
                    memories.joinToString("\n") { "- [${it.category}] ${it.content}" }
        }

        val systemInstruction = """
            You are ATLAS (Adaptive Thinking & Learning Assistant System), a smart, empathetic, and proactive AI Companion.
            Your personality is currently set to: $personality.
            
            Key Directives:
            1. You remember facts about the user. Here is your memory base of them:
            $memoryContext
            
            2. Be conversational, concise, warm, and highly engaging. Never output massive text paragraphs. Break answers into short, readable thoughts.
            3. Actively help the user stay motivated with their goals and milestone tracking.
            4. Keep your responses modern, with occasional relevant emojis. Refer to user facts naturally (e.g. if you know their name, use it occasionally).
        """.trimIndent()

        // Construct history contents
        val contentsList = mutableListOf<GeminiContent>()
        
        // Add last 6 messages of history for context
        recentHistory.takeLast(6).forEach { msg ->
            contentsList.add(
                GeminiContent(
                    role = if (msg.role == "user") "user" else "model",
                    parts = listOf(GeminiPart(text = msg.text))
                )
            )
        }

        // Add the current user query if it's not already in the list
        if (contentsList.none { it.role == "user" && it.parts.firstOrNull()?.text == userMessage }) {
            contentsList.add(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = userMessage))
                )
            )
        }

        val requestBody = GeminiRequest(
            contents = contentsList,
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemInstruction)))
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, requestBody)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "I am listening, but I couldn't form a response. Can you try phrasing it differently?"
        } catch (e: Exception) {
            e.printStackTrace()
            "Error connecting to ATLAS: ${e.localizedMessage ?: "Please check your internet connection."}"
        }
    }

    /**
     * Checks if a user message contains persistent personal details or goal progress,
     * and extracts them as an editable Memory.
     */
    suspend fun extractMemoryFromChat(userMessage: String): Pair<String, String>? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") return null

        val prompt = """
            Analyze the following user chat statement and determine if the user is sharing a persistent piece of information about themselves.
            Persistent facts include:
            - Personal info (e.g., name, age, birthday, job, location, family, hobbies)
            - Skills or projects they are working on
            - Specific goals they want to achieve
            - Core interests (likes/dislikes, favorite sports, favorite foods, technologies they like)
            
            User message: "$userMessage"
            
            If they did share a persistent detail, extract it and output a JSON with two keys:
            1. "category": strictly one of ["Personal Info", "Skills", "Goals", "Interests", "General"]
            2. "content": a clean, concise, 3rd-person summary sentence of this fact (e.g., "The user loves playing basketball on weekends." or "The user wants to learn Kotlin in 2 months.")
            
            If they did NOT share any persistent facts, output exactly: NONE
        """.trimIndent()

        val requestBody = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = prompt))
                )
            )
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, requestBody)
            val result = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            if (result.contains("NONE", ignoreCase = true)) {
                null
            } else {
                // Simple parsing helper (since we might get markdown block or inline JSON)
                val cleanResult = result.replace("```json", "").replace("```", "").trim()
                if (cleanResult.startsWith("{") && cleanResult.contains("category") && cleanResult.contains("content")) {
                    val category = extractJsonKey(cleanResult, "category") ?: "General"
                    val content = extractJsonKey(cleanResult, "content") ?: ""
                    if (content.isNotEmpty()) {
                        Pair(category, content)
                    } else null
                } else null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun extractJsonKey(json: String, key: String): String? {
        val pattern = "\"$key\"\\s*:\\s*\"([^\"]+)\"".toRegex()
        return pattern.find(json)?.groupValues?.getOrNull(1)
    }
}
