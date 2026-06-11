package com.example.data.service

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AIResponse(
    val intent: String, // "POWER_OFF", "POWER_ON", "VOLUME_UP", "VOLUME_DOWN", "MUTE", "LAUNCH_APP", "SETTINGS", "UNKNOWN"
    val extraValue: String? = null, // e.g. "YouTube", "Netflix"
    val message: String
)

object GeminiRemoteService {
    private const val MODEL = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun processCommand(commandText: String, isBengali: Boolean): AIResponse = withContext(Dispatchers.IO) {
        try {
            val jsonString = processVoiceCommandToJson(commandText, isBengali)
            val contentJson = JSONObject(jsonString)
            val intent = contentJson.optString("intent", "UNKNOWN")
            val extraValue = if (contentJson.isNull("extra")) null else contentJson.optString("extra", null)
            val msg = contentJson.optString("message", if (isBengali) "কমান্ড সম্পন্ন করা সম্ভব হয়নি।" else "Command completed.")
            AIResponse(intent, extraValue, msg)
        } catch (e: Exception) {
            e.printStackTrace()
            parseLocalCommand(commandText.lowercase(), isBengali)
        }
    }

    /**
     * Processes a natural language voice command/transcript directly into an actionable JSON command
     * for the remote control system.
     * Returns a JSON string containing the action, extra parameters, and client response.
     */
    suspend fun processVoiceCommandToJson(voiceTranscript: String, isBengali: Boolean): String = withContext(Dispatchers.IO) {
        val lowercaseCmd = voiceTranscript.lowercase()
        val fallbackJson = getLocalFallbackJson(lowercaseCmd, isBengali)

        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Return local parsed fallback immediately
            return@withContext fallbackJson
        }

        try {
            val systemInstruction = "You are Smart Remote Pro's intelligent voice command processor. Interpret the user's natural language voice command and translate it into a structured command action. " +
                    "Return ONLY a clean JSON object with this exact shape: {\"intent\":\"ACTION\",\"extra\":\"VALUE\",\"message\":\"REPLY\"}.\n" +
                    "Allowed ACTION values: POWER_OFF, POWER_ON, VOLUME_UP, VOLUME_DOWN, MUTE, LAUNCH_APP, SETTINGS, UNKNOWN.\n" +
                    "extra is the app name (netflix, youtube) if action is LAUNCH_APP, otherwise null.\n" +
                    "message is a luxurious, premium response acknowledging the action in ${if (isBengali) "Bengali" else "English"} language."

            val jsonPayload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", voiceTranscript) })
                        })
                    })
                })
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", systemInstruction) })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("responseMimeType", "application/json")
                    put("temperature", 0.1)
                })
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBodyStr = response.body?.string() ?: ""
                val rootJson = JSONObject(responseBodyStr)
                val candidates = rootJson.getJSONArray("candidates")
                val parts = candidates.getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                val textResponse = parts.getJSONObject(0).getString("text")
                
                // Verify it's a valid JSON block
                JSONObject(textResponse)
                return@withContext textResponse
            } else {
                return@withContext fallbackJson
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext fallbackJson
        }
    }

    private fun getLocalFallbackJson(command: String, isBengali: Boolean): String {
        val intent: String
        val extra: String?
        val message: String

        if (isBengali) {
            when {
                command.contains("বন্ধ") || command.contains("পাওয়ার") || command.contains("off") -> {
                    intent = "POWER_OFF"
                    extra = null
                    message = "টিভির পাওয়ার বন্ধ করা হচ্ছে।"
                }
                command.contains("চালু") || command.contains("on") -> {
                    intent = "POWER_ON"
                    extra = null
                    message = "টিভি চালু করার সিগন্যাল পাঠানো হচ্ছে।"
                }
                command.contains("আওয়াজ বাড়াও") || command.contains("শব্দ বাড়াও") || command.contains("sound up") || command.contains("volume up") -> {
                    intent = "VOLUME_UP"
                    extra = null
                    message = "টিভির আওয়াজ বাড়ানো হচ্ছে।"
                }
                command.contains("কমাও") || command.contains("আওয়াজ কমাও") || command.contains("volume down") -> {
                    intent = "VOLUME_DOWN"
                    extra = null
                    message = "টিভির আওয়াজ কমানো হচ্ছে।"
                }
                command.contains("মিউট") || command.contains("শব্দ বন্ধ") || command.contains("mute") -> {
                    intent = "MUTE"
                    extra = null
                    message = "টিভির শব্দ নিঃশব্দ (মিউট) করা হলো।"
                }
                command.contains("ইউটিউব") || command.contains("youtube") -> {
                    intent = "LAUNCH_APP"
                    extra = "YouTube"
                    message = "স্মার্ট টিভিতে ইউটিউব চালু করা হচ্ছে।"
                }
                command.contains("নেটফ্লিক্স") || command.contains("netflix") -> {
                    intent = "LAUNCH_APP"
                    extra = "Netflix"
                    message = "স্মার্ট টিভিতে নেটফ্লিক্স ওপেন হচ্ছে।"
                }
                command.contains("সেটিংস") || command.contains("settings") -> {
                    intent = "SETTINGS"
                    extra = null
                    message = "সিস্টেম সেটিংস প্যানেল খোলা হচ্ছে।"
                }
                else -> {
                    intent = "UNKNOWN"
                    extra = null
                    message = "আমি দুঃখিত, আপনার কমান্ডটি বুঝতে পারিনি। অনুগ্রহ করে আবার চেষ্টা করুন!"
                }
            }
        } else {
            when {
                command.contains("power off") || command.contains("turn off") || command.contains("shutdown") -> {
                    intent = "POWER_OFF"
                    extra = null
                    message = "Sending premium power down toggle."
                }
                command.contains("power on") || command.contains("turn on") -> {
                    intent = "POWER_ON"
                    extra = null
                    message = "Sending power up signal."
                }
                command.contains("volume up") || command.contains("increase volume") || command.contains("louder") -> {
                    intent = "VOLUME_UP"
                    extra = null
                    message = "Volume increased."
                }
                command.contains("volume down") || command.contains("decrease volume") || command.contains("quieter") -> {
                    intent = "VOLUME_DOWN"
                    extra = null
                    message = "Volume decreased."
                }
                command.contains("mute") -> {
                    intent = "MUTE"
                    extra = null
                    message = "Audio stream muted successfully."
                }
                command.contains("youtube") -> {
                    intent = "LAUNCH_APP"
                    extra = "YouTube"
                    message = "Launching official YouTube client on TV."
                }
                command.contains("netflix") -> {
                    intent = "LAUNCH_APP"
                    extra = "Netflix"
                    message = "Opening Netflix on active connected TV."
                }
                command.contains("settings") -> {
                    intent = "SETTINGS"
                    extra = null
                    message = "Opening Smart Remote Settings index."
                }
                else -> {
                    intent = "UNKNOWN"
                    extra = null
                    message = "Command received. Processing smart routine signal."
                }
            }
        }

        val json = JSONObject().apply {
            put("intent", intent)
            if (extra == null) {
                put("extra", JSONObject.NULL)
            } else {
                put("extra", extra)
            }
            put("message", message)
        }
        return json.toString()
    }

    private fun parseLocalCommand(command: String, isBengali: Boolean): AIResponse {
        return if (isBengali) {
            when {
                command.contains("বন্ধ") || command.contains("পাওয়ার") || command.contains("off") -> {
                    AIResponse("POWER_OFF", null, "টিভির পাওয়ার বন্ধ করা হচ্ছে।")
                }
                command.contains("চালু") || command.contains("on") -> {
                    AIResponse("POWER_ON", null, "টিভি চালু করার সিগন্যাল পাঠানো হচ্ছে।")
                }
                command.contains("আওয়াজ বাড়াও") || command.contains("শব্দ বাড়াও") || command.contains("sound up") || command.contains("volume up") -> {
                    AIResponse("VOLUME_UP", null, "টিভির আওয়াজ বাড়ানো হচ্ছে।")
                }
                command.contains("কমাও") || command.contains("আওয়াজ কমাও") || command.contains("volume down") -> {
                    AIResponse("VOLUME_DOWN", null, "টিভির আওয়াজ কমানো হচ্ছে।")
                }
                command.contains("মিউট") || command.contains("শব্দ বন্ধ") || command.contains("mute") -> {
                    AIResponse("MUTE", null, "টিভির শব্দ নিঃশব্দ (মিউট) করা হলো।")
                }
                command.contains("ইউটিউব") || command.contains("youtube") -> {
                    AIResponse("LAUNCH_APP", "YouTube", "স্মার্ট টিভিতে ইউটিউব চালু করা হচ্ছে।")
                }
                command.contains("নেটফ্লিক্স") || command.contains("netflix") -> {
                    AIResponse("LAUNCH_APP", "Netflix", "স্মার্ট টিভিতে নেটফ্লিক্স ওপেন হচ্ছে।")
                }
                command.contains("সেটিংস") || command.contains("settings") -> {
                    AIResponse("SETTINGS", null, "সিস্টেম সেটিংস প্যানেল খোলা হচ্ছে।")
                }
                else -> {
                    AIResponse("UNKNOWN", null, "আমি দুঃখিত, আপনার কমান্ডটি বুঝতে পারিনি। অনুগ্রহ করে আবার চেষ্টা করুন!")
                }
            }
        } else {
            when {
                command.contains("power off") || command.contains("turn off") || command.contains("shutdown") -> {
                    AIResponse("POWER_OFF", null, "Sending premium power down toggle.")
                }
                command.contains("power on") || command.contains("turn on") -> {
                    AIResponse("POWER_ON", null, "Sending power up signal.")
                }
                command.contains("volume up") || command.contains("increase volume") || command.contains("louder") -> {
                    AIResponse("VOLUME_UP", null, "Volume increased.")
                }
                command.contains("volume down") || command.contains("decrease volume") || command.contains("quieter") -> {
                    AIResponse("VOLUME_DOWN", null, "Volume decreased.")
                }
                command.contains("mute") -> {
                    AIResponse("MUTE", null, "Audio stream muted successfully.")
                }
                command.contains("youtube") -> {
                    AIResponse("LAUNCH_APP", "YouTube", "Launching official YouTube client on TV.")
                }
                command.contains("netflix") -> {
                    AIResponse("LAUNCH_APP", "Netflix", "Opening Netflix on active connected TV.")
                }
                command.contains("settings") -> {
                    AIResponse("SETTINGS", null, "Opening Smart Remote Settings index.")
                }
                else -> {
                    AIResponse("UNKNOWN", null, "Command received. Processing smart routine signal.")
                }
            }
        }
    }
}
