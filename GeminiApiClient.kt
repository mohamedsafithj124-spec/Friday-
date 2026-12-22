package com.friday.assistant.data

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiApiClient(apiKey: String) {
    private val model = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = apiKey,
        systemInstruction = content {
            text("நீங்கள் ஃப்ரைடே (Friday) என்ற ஸ்மார்ட் ஏஐ அசிஸ்டண்ட். பயனருக்குத் தமிழ் அல்லது ஆங்கிலத்தில் சுருக்கமாகவும் தெளிவாகவும் உதவவும்.")
        }
    )

    private val chat = model.startChat()

    suspend fun askFriday(userMessage: String): String = withContext(Dispatchers.IO) {
        try {
            val response = chat.sendMessage(userMessage)
            response.text ?: "மன்னிக்கவும், பதில் பெற முடியவில்லை."
        } catch (e: Exception) {
            "பிழை ஏற்பட்டுள்ளது: ${e.localizedMessage}"
        }
    }
}
