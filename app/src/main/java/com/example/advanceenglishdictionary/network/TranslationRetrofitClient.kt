package com.example.advanceenglishdictionary.network

import com.example.advanceenglishdictionary.models.api.TranslationResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// ════════════════════════════════════════════════════════════════
//  FILE PURPOSE
//  This file has two things:
//    1. TranslationApiService  → describes WHAT to call (the endpoint)
//    2. TranslationRetrofitClient → describes HOW to call it (networking setup)
//
//  HOW TO USE (from an Activity or ViewModel):
//    val response = TranslationRetrofitClient.apiService.translate("Hello", "en|ur")
//    val result   = response.body()?.responseData?.translatedText
//
//  LANGUAGE PAIR FORMAT:
//    "sourceCode|targetCode"  e.g.  "en|ur"  or  "fr|hi"
//    Language codes come from languages.json → "language_code" field.
// ════════════════════════════════════════════════════════════════


// ══ 1. API SERVICE INTERFACE ════════════════════════════════════
//
//  Retrofit reads this interface and generates the actual HTTP code.
//  You just define the endpoint — no manual HTTP code needed.

interface TranslationApiService {

    /**
     * Translates [text] from one language to another via the MyMemory API.
     *
     * HTTP call: GET https://api.mymemory.translated.net/get?q={text}&langpair={langPair}&mt=1
     *
     * @param text      The text to translate (e.g. "Hello").
     * @param langPair  Source and target language codes separated by "|"
     *                  (e.g. "en|ur" for English → Urdu).
     * @param mt        Machine Translation flag.
     *                  1 = force machine translation (DEFAULT — avoids crowd-sourced
     *                      offensive or wrong translations entered by random users).
     *                  0 = allow crowd-sourced human translations (not recommended —
     *                      anyone can submit any translation, including wrong/offensive ones).
     * @return          [Response] wrapping [TranslationResponse].
     *                  Use response.body()?.isSuccess to check for success.
     *                  Use response.body()?.responseData?.translatedText for the result.
     */
    @GET("get")
    suspend fun translate(
        @Query("q")        text: String,
        @Query("langpair") langPair: String,
        @Query("mt")       mt: Int = 1          // Always 1 — forces clean machine translation
    ): Response<TranslationResponse>
}


// ══ 2. RETROFIT CLIENT (Singleton) ══════════════════════════════
//
//  Using a Kotlin `object` makes this a singleton — only one instance
//  exists for the whole app lifetime. The `by lazy` keyword means each
//  property is created only the first time it is accessed.

object TranslationRetrofitClient {

    private const val BASE_URL        = "https://api.mymemory.translated.net/"
    private const val TIMEOUT_SECONDS = 30L

    // Logs every request and response body to Logcat (useful for debugging)
    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    // OkHttp is the underlying HTTP client Retrofit uses
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    // Retrofit instance — wires together the base URL, HTTP client, and JSON converter
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create()) // converts JSON → data class
            .build()
    }

    /**
     * The single entry point to call the Translation API.
     *
     * Example usage:
     *   val response = TranslationRetrofitClient.apiService.translate("Hello", "en|ur")
     *   val text     = response.body()?.responseData?.translatedText ?: "Translation failed"
     */
    val apiService: TranslationApiService by lazy {
        retrofit.create(TranslationApiService::class.java)
    }
}
