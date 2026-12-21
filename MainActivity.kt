package com.soyoai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SoyoApp() }
    }
}

private data class ChatLine(val text: String, val fromUser: Boolean)

@Composable
private fun SoyoApp() {
    val scope = rememberCoroutineScope()
    val lines = remember {
        mutableStateListOf(
            ChatLine("Merhaba! Ben SOYO AI. Mesaj taslağı hazırlayabilir, metinlerini düzenleyebilir ve profil açıklamalarını analiz edebilirim.", false)
        )
    }
    var apiKey by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var showKey by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    val dark = Color(0xFF17191F)

    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFE84B5B), background = dark, surface = Color(0xFF242832))) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("SOYO AI", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Akıllı mesaj ve metin asistanı", color = Color.LightGray)
                }
                TextButton(onClick = { showKey = !showKey }) { Text("API anahtarı") }
            }
            if (showKey) {
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("OpenAI API anahtarı") },
                    placeholder = { Text("sk-...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text(
                    "Anahtar yalnızca bu oturumda bellekte tutulur; uygulama kapanınca silinir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                AssistChip(
                    onClick = { input = "Aşağıdaki mesaja doğal, kısa ve saygılı bir cevap taslağı hazırla: " },
                    label = { Text("Cevap taslağı") }
                )
                AssistChip(
                    onClick = { input = "Bu profil açıklamasını değerlendir ve geliştirme önerileri ver: " },
                    label = { Text("Profil analizi") }
                )
            }
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(lines) { line ->
                    Surface(
                        color = if (line.fromUser) Color(0xFF3B4352) else Color(0xFF292E39),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(line.text, modifier = Modifier.padding(12.dp))
                    }
                }
                if (busy) item { Text("Yanıt hazırlanıyor…", color = Color.LightGray) }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Mesajını yaz…") }
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val prompt = input.trim()
                    if (prompt.isEmpty() || busy) return@Button
                    if (apiKey.isBlank()) {
                        error = "Önce OpenAI API anahtarını gir."
                        showKey = true
                        return@Button
                    }
                    val history = lines.toList()
                    lines.add(ChatLine(prompt, true))
                    input = ""
                    busy = true
                    error = null
                    scope.launch {
                        try {
                            lines.add(ChatLine(callOpenAI(apiKey.trim(), history.takeLast(12), prompt), false))
                        } catch (e: Exception) {
                            error = "İstek başarısız: ${e.message ?: "Bağlantıyı kontrol et."}"
                        } finally {
                            busy = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !busy
            ) {
                Text(if (busy) "Bekle…" else "Gönder")
            }
        }
    }
}

private suspend fun callOpenAI(key: String, history: List<ChatLine>, prompt: String): String =
    withContext(Dispatchers.IO) {
        val client = OkHttpClient.Builder().callTimeout(60, TimeUnit.SECONDS).build()
        val inputArray = JSONArray()
        history.forEach { line ->
            inputArray.put(
                JSONObject()
                    .put("role", if (line.fromUser) "user" else "assistant")
                    .put("content", line.text)
            )
        }
        inputArray.put(JSONObject().put("role", "user").put("content", prompt))
        val body = JSONObject()
            .put("model", "gpt-4.1-mini")
            .put("input", inputArray)
            .toString()
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("https://api.openai.com/v1/responses")
            .header("Authorization", "Bearer $key")
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}: ${raw.take(300)}")
            }
            val json = JSONObject(raw)
            val output = json.optJSONArray("output") ?: JSONArray()
            val texts = mutableListOf<String>()
            for (i in 0 until output.length()) {
                val content = output.optJSONObject(i)?.optJSONArray("content") ?: continue
                for (j in 0 until content.length()) {
                    val part = content.optJSONObject(j) ?: continue
                    if (part.optString("type") == "output_text") {
                        texts.add(part.optString("text"))
                    }
                }
            }
            texts.joinToString("\n").ifBlank { "Yanıt metni alınamadı." }
        }
    }
