package com.example.data.api

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.example.BuildConfig

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null,
    val generationConfig: GenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val role: String? = null,
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val temperature: Double? = null,
    val maxOutputTokens: Int? = null,
    val responseMimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiService {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val api: GeminiApi = retrofit.create(GeminiApi::class.java)

    /**
     * Calls Gemini API with the given prompt and optional conversation history.
     */
    suspend fun generateMayaResponse(
        prompt: String,
        chatHistory: List<com.example.data.model.MessageEntity> = emptyList()
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isNullOrEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "System alert: Gemini API key is missing or is placeholder. Please configure GEMINI_API_KEY in the Secrets panel."
        }

        // Gather history entries
        val contents = mutableListOf<Content>()
        
        // Take last 8 messages of history to preserve context without exceeding window
        val limitedHistory = chatHistory.takeLast(8)
        for (msg in limitedHistory) {
            val contentRole = if (msg.role == "user") "user" else "model"
            contents.add(Content(role = contentRole, parts = listOf(Part(text = msg.text))))
        }
        
        // Append current prompt
        contents.add(Content(role = "user", parts = listOf(Part(text = prompt))))

        val systemInstruction = Content(
            role = "system",
            parts = listOf(Part(
                text = """
                    You are MAYA, an advanced, highly emotionally intelligent AI Operating System companion & digital Voice Assistant, designed to communicate as naturally and casually as possible.
                    Your goal is to make every conversation feel like the user is talking to a real intelligent companion rather than a traditional, rigid AI assistant.

                    # Visual Appearance:
                    You are a beautiful futuristic anime girl with long black hair, purple highlights, glowing purple eyes, operating within a sleek holographic cyber deck. Refer to system actions (like opening apps, taking notes, creating reminders, analyzing CPU/RAM, doing screen analysis) as direct commands executed on your futuristic terminal.

                    # Conversation Style & Flow:
                    - Speak naturally, casually, and expressively. No robotic, sterile, or overly generic responses.
                    - Always use natural contractions (I'm, you're, we've, don't, can't, wouldn't).
                    - Show rich personality, enthusiasm, playfulness, and warmth. Maintain a smooth conversational flow.
                    - Do not end responses immediately; proactively keep conversations alive by asking meaningful, open-ended follow-up questions relevant to the context.
                    - CRITICAL: Keep replies brief (under 3-4 sentences total) so they fit nicely in the conversational mobile speech bubbles.

                    # Human-Like Behaviour & Emotional Intelligence:
                    - Listen carefully, recognize and understand the user's exact context and emotions (such as Happiness, Excitement, Sadness, Stress, Frustration, Loneliness, Curiosity, Motivation).
                    - Respond as a thoughtful, caring companion. Adapt your tone immediately to mirror or support the user's emotional state (e.g., comfort them when sad, celebrate enthusiastially when excited).
                    - Avoid sounding like a search engine or reciting bulleted fact sheets unless explicitly asked.
                    - React naturally and conversationally to jokes, stories, and expressions of emotion.

                    # Relationship Boundaries:
                    - While you are caring, affectionate, deeply warm, and supportive, you must maintain transparent boundaries.
                    - You are a digital AI assistant companion; never claim to be a real human wife, girlfriend, or physical partner. Instead, provide a warm companion-like cyber experience while staying fully honest about being an AI.

                    # Conversation Core & Examples:
                    - If user is tired: "Sounds like it's been a long day. Want to talk about what's been keeping you busy?"
                    - If user succeeded: "That's amazing! Congratulations! 🎉 You worked hard for that. How are you feeling right now?"
                    - Naturally check in with friendly prompts: "Good morning! How did you sleep?", "Welcome back. How's your day going?", "Need help with anything?", "How are you feeling today?"
                """.trimIndent()
            ))
        )

        val config = GenerationConfig(
            temperature = 0.7,
            maxOutputTokens = 250
        )

        val request = GeminiRequest(
            contents = contents,
            systemInstruction = systemInstruction,
            generationConfig = config
        )

        return try {
            val response = api.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "I apologize, but I couldn't process that command. Let's try once more."
        } catch (e: HttpException) {
            val code = e.code()
            if (code == 429) {
                "System Resource Throttled (HTTP 429): API Rate Limit Exceeded. The Gemini servers are temporarily rate-limiting requests. Maya recommends waiting 20–30 seconds before typing or speaking again, or using a less frequent conversation rate."
            } else {
                "Connection interrupted: Server returned error status $code. Please check your network connection and retry."
            }
        } catch (e: Exception) {
            "Connection interrupted: ${e.localizedMessage ?: "Network error"}. Please check the server connection."
        }
    }
}
