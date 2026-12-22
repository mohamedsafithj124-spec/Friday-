package com.friday.assistant

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.friday.assistant.data.GeminiApiClient
import kotlinx.coroutines.launch
import java.util.Locale

data class ChatMessage(val sender: String, val text: String)

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var geminiClient: GeminiApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        geminiClient = GeminiApiClient(BuildConfig.GEMINI_API_KEY)

        setContent {
            MaterialTheme {
                FridayScreen(
                    onSend = { prompt -> geminiClient.askFriday(prompt) },
                    onSpeak = { reply -> tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "friday_tts") }
                )
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("ta", "IN")
        }
    }

    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}

@Composable
fun FridayScreen(
    onSend: suspend (String) -> String,
    onSpeak: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val messages = remember { mutableStateListOf(ChatMessage("Friday", "வணக்கம்! நான் ஃப்ரைடே. உங்களுக்கு எப்படி உதவட்டும்?")) }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(messages) { msg ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = msg.sender, style = MaterialTheme.typography.labelMedium)
                        Text(text = msg.text, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        if (isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("ஃப்ரைடேவிடம் கேளுங்கள்...") }
            )
            Button(
                enabled = !isLoading && input.isNotBlank(),
                onClick = {
                    val userText = input.trim()
                    input = ""
                    messages.add(ChatMessage("நீங்கள்", userText))
                    isLoading = true
                    scope.launch {
                        val reply = onSend(userText)
                        messages.add(ChatMessage("Friday", reply))
                        onSpeak(reply)
                        isLoading = false
                    }
                }
            ) {
                Text("அனுப்பு")
            }
        }
    }
}
