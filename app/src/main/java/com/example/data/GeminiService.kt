package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent?
)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: GeminiApi = retrofit.create(GeminiApi::class.java)

    /**
     * Call the Gemini API to get raw text response
     */
    suspend fun querySage(prompt: String, systemPrompt: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API Key is not set or using placeholder. Falling back to Scroll of Divine Wisdom.")
            return@withContext getLocalSageFallback(prompt)
        }

        val request = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
            systemInstruction = systemPrompt?.let { GeminiContent(parts = listOf(GeminiPart(text = it))) }
        )

        try {
            val response = api.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "The Ink Sage nods in silent contemplation, leaving a drop of black ink upon your scroll."
        } catch (e: Exception) {
            Log.e(TAG, "Gemini API call failed", e)
            getLocalSageFallback(prompt)
        }
    }

    /**
     * Fallback responses so the gameplay remains highly stylized, smart, and fully playable offline
     */
    private fun getLocalSageFallback(prompt: String): String {
        val promptLower = prompt.lowercase()
        return when {
            promptLower.contains("validate") || promptLower.contains("organization") -> {
                "The Ancient Ink Sage reviews your calligraphic scroll... [Local Seal: APPROVED]. Your lineup demonstrates a flow of destiny. Let none challenge its bounds."
            }
            promptLower.contains("vs") || promptLower.contains("versus") || promptLower.contains("debate") -> {
                val chars = prompt.split(Regex("(?i)vs"))
                val c1 = chars.getOrNull(0)?.replace(Regex("(?i)evaluate matchup between|who wins:"), "")?.trim() ?: "Fighter Alpha"
                val c2 = chars.getOrNull(1)?.trim() ?: "Fighter Beta"
                """
                🏯 [Ancient Ink Sage Commentary]
                The Scroll of Destiny unfurls! In this high-tension debate:
                ⚔️ $c1 vs $c2
                
                Analyzing energy wavelengths and legendary lore:
                If both clash in the neutral dimension, $c1 leverages extreme battle acumen, while $c2 unleashes ancient concepts of reality manipulation. 
                
                The wind howls. By the laws of the Calligraphy Court, this battle rests on a razor's edge. 
                👉 [Local Verdict]: Cast your real-time votes! The crowd's friction shall manifest the true champion of this epoch!
                """.trimIndent()
            }
            promptLower.contains("motto") || promptLower.contains("slogan") -> {
                "🏯 'Through Ink, We Conquer Galaxies; Through Blood, We Stamp Our Seal.' 🏯"
            }
            else -> {
                "The Ink Sage speaks: 'The cosmos is but ink on paper. Let your debating spirit flow like a cascading river. Draft your recruits and let the battle of concepts begin!'"
            }
        }
    }
}
