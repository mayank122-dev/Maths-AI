package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// --- Moshi Datatypes for Gemini API ---

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val temperature: Float? = null,
    val topP: Float? = null,
    val topK: Int? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content? = null
)

// --- Retrofit Setup ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

class GeminiApiHelper {
    suspend fun explainMathWithAi(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Student AI Help key not configured. Please supply a valid GEMINI_API_KEY inside AI Studio Secrets panel."
        }

        val systemPrompt = "You are an exceptionally engaging, friendly, and patient student math tutor AI. " +
                "Your goal is to make math feel incredibly simple, accessible, and fun! Avoid dry, overly complex jargon. " +
                "Use a warm, encouraging student-friendly tone, clear analogies, and slow, step-by-step guidance. " +
                "You MUST structure your response with these exact header sections (exactly with the triple hashes ###, on their own lines):\n\n" +
                "### CONCEPT OVERVIEW\n" +
                "Provide a super simple, easy-to-understand 2-3 sentence overview of the concept or logic being used, ideally using a helpful real-world comparison or analogy.\n\n" +
                "### STEP-BY-STEP SOLUTION\n" +
                "Break down the calculation step-by-step. Each step must be clearly numbered (Step x) and explain what is being done in simple terms. Put equations on their own lines, wrapped in single backticks (e.g., `x = 2`).\n\n" +
                "### FINAL ANSWER\n" +
                "State the final value or answer in a single bold, bright line. Keep it very short."

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            ),
            generationConfig = GenerationConfig(
                temperature = 0.5f
            ),
            systemInstruction = Content(
                parts = listOf(Part(text = systemPrompt))
            )
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "No tutoring explanation returned. Please rewrite or simplify your question."
        } catch (e: Exception) {
            "Offline or network connection error. Unable to contact AI math assistant: ${e.localizedMessage}"
        }
    }

    suspend fun solveEquationWithAi(expression: String, variablesToSolve: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Student AI Help key not configured. Please supply a valid GEMINI_API_KEY inside AI Studio Secrets panel."
        }

        val systemPrompt = "You are a friendly, expert student math solver. " +
                "You make solving equations look easy! Avoid dry formulas or scary walls of text. Be encouraging and exceptionally clear.\n" +
                "You MUST structure your response with these exact header sections (exactly with the triple hashes ###, on their own lines):\n\n" +
                "### CONCEPT OVERVIEW\n" +
                "Briefly explain the algebraic strategy or formula we'll use (e.g., 'To solve this quadratic equation, we\\'ll use factoring because the coefficients are simple whole numbers.').\n\n" +
                "### STEP-BY-STEP SOLUTION\n" +
                "List each algebraic step clearly. Number each step (Step x) explaining exactly what is being done. Keep the actual equations on their own lines wrapped in single backticks (e.g., `x = 3`).\n\n" +
                "### FINAL ANSWER\n" +
                "State the solved values for each variable clearly in a single bold, bright line."

        val prompt = "Solve the following equation(s) step-by-step:\n" +
                "Equation(s):\n$expression\n" +
                (if (variablesToSolve.isNotEmpty()) "Variables to find: $variablesToSolve\n" else "") +
                "Remember to output strictly using the three header sections: ### CONCEPT OVERVIEW, ### STEP-BY-STEP SOLUTION, and ### FINAL ANSWER."

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            ),
            generationConfig = GenerationConfig(
                temperature = 0.2f
            ),
            systemInstruction = Content(
                parts = listOf(Part(text = systemPrompt))
            )
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "No step-by-step derivation returned. Check equation formatting."
        } catch (e: Exception) {
            "Offline or network connection error. Unable to contact AI solver: ${e.localizedMessage}"
        }
    }
}
