package com.example.advanceenglishdictionary.repository

import com.example.advanceenglishdictionary.models.api.TranslationResponse
import com.example.advanceenglishdictionary.network.TranslationRetrofitClient
import com.example.advanceenglishdictionary.ui.state.UiState

// ════════════════════════════════════════════════════════════════
//  TranslationRepository
//
//  Sits between the ViewModel and TranslationRetrofitClient.
//  Its single job: call the API and translate the raw Retrofit
//  response into a UiState the ViewModel can observe.
//
//  HOW TO USE (from a ViewModel):
//    private val repository = TranslationRepository()
//    val state = repository.translate("Hello", "en", "ur")
// ════════════════════════════════════════════════════════════════

class TranslationRepository {

    private val apiService = TranslationRetrofitClient.apiService

    /**
     * Translates [text] from [sourceLangCode] into [targetLangCode].
     *
     * @param text           The text to translate (e.g. "Hello").
     * @param sourceLangCode ISO language code for input  (e.g. "en").
     * @param targetLangCode ISO language code for output (e.g. "ur").
     * @return [UiState.Success] containing the [TranslationResponse],
     *         [UiState.Error]   with a human-readable message on failure.
     *
     * This is a suspend function — it must be called from a coroutine or
     * another suspend function (e.g. inside viewModelScope.launch).
     */
    suspend fun translate(
        text: String,
        sourceLangCode: String,
        targetLangCode: String
    ): UiState<TranslationResponse> {

        // Guard — never send an empty query to the API
        if (text.isBlank()) {
            return UiState.Error("Please enter text to translate.")
        }

        // Guard — source and target must not be the same language
        if (sourceLangCode.equals(targetLangCode, ignoreCase = true)) {
            return UiState.Error("Source and target languages must be different.")
        }

        return try {
            val langPair = "$sourceLangCode|$targetLangCode"   // e.g. "en|ur"
            val response = apiService.translate(text.trim(), langPair)

            if (response.isSuccessful) {
                val body = response.body()

                when {
                    // Body is null — should not happen but guard anyway
                    body == null -> {
                        UiState.Error("Empty response from translation server.")
                    }

                    // API-level success check (responseStatus 200 as Int or String)
                    body.isSuccess -> {
                        UiState.Success(body)
                    }

                    // Quota used up for today
                    body.quotaFinished == true -> {
                        UiState.Error("Daily translation quota exceeded. Try again tomorrow.")
                    }

                    // Any other API-level failure
                    else -> {
                        val detail = body.responseDetails?.takeIf { it.isNotBlank() }
                            ?: "Translation failed (status: ${body.responseStatus})."
                        UiState.Error(detail)
                    }
                }

            } else {
                // HTTP-level error (4xx / 5xx)
                val errorMessage = when (response.code()) {
                    429  -> "Too many requests. Please wait a moment and try again."
                    500  -> "Translation server is currently unavailable. Try later."
                    else -> "Error ${response.code()}: ${response.message()}"
                }
                UiState.Error(errorMessage)
            }

        } catch (e: java.net.UnknownHostException) {
            // Device is offline or DNS failed
            UiState.Error("No internet connection. Please check your network and try again.")
        } catch (e: java.net.SocketTimeoutException) {
            // Request took longer than the timeout configured in TranslationRetrofitClient
            UiState.Error("The request timed out. Please try again.")
        } catch (e: Exception) {
            // Catch-all for any other unexpected error
            UiState.Error("An unexpected error occurred: ${e.localizedMessage}")
        }
    }
}
