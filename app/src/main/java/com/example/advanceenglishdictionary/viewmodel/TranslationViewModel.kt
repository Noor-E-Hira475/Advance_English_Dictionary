package com.example.advanceenglishdictionary.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.advanceenglishdictionary.models.api.TranslationResponse
import com.example.advanceenglishdictionary.repository.TranslationRepository
import com.example.advanceenglishdictionary.ui.state.UiState
import kotlinx.coroutines.launch

// ════════════════════════════════════════════════════════════════
//  TranslationViewModel
//
//  Bridges TranslationRepository (data layer) and the UI (Activity).
//  Exposes LiveData that the Activity observes to update its views.
//
//  HOW TO USE (from an Activity):
//
//    private val viewModel: TranslationViewModel by viewModels {
//        TranslationViewModelFactory(TranslationRepository())
//    }
//
//    // Observe translation result
//    viewModel.translationState.observe(this) { state ->
//        when (state) {
//            is UiState.Idle    -> { /* initial / reset state */ }
//            is UiState.Loading -> showLoading(true)
//            is UiState.Success -> {
//                showLoading(false)
//                showTranslation(state.data.responseData.translatedText)
//            }
//            is UiState.Error   -> {
//                showLoading(false)
//                showError(state.message)
//            }
//        }
//    }
//
//    // Trigger a translation
//    viewModel.translate("Hello", "en", "ur")
// ════════════════════════════════════════════════════════════════

class TranslationViewModel(
    private val repository: TranslationRepository
) : ViewModel() {

    // ══ State ═══════════════════════════════════════════════════

    private val _translationState = MutableLiveData<UiState<TranslationResponse>>(UiState.Idle)

    /**
     * The UI observes this LiveData.
     * It cycles through: Idle → Loading → Success(data) | Error(message)
     */
    val translationState: LiveData<UiState<TranslationResponse>> get() = _translationState

    // Tracks the last request to avoid duplicate API calls for identical input
    private var lastRequestKey: String = ""

    // ══ Public API ══════════════════════════════════════════════

    /**
     * Translates [text] from [sourceLangCode] into [targetLangCode].
     * Skips the call if text is blank or the exact same request was just made.
     *
     * @param text           Text to translate (e.g. "Hello").
     * @param sourceLangCode ISO language code for input  (e.g. "en").
     * @param targetLangCode ISO language code for output (e.g. "ur").
     */
    fun translate(text: String, sourceLangCode: String, targetLangCode: String) {
        val trimmed = text.trim()

        // Skip if input is empty
        if (trimmed.isEmpty()) return

        // Skip if this exact request was already made (avoids re-call on screen rotation)
        val requestKey = "$trimmed|$sourceLangCode|$targetLangCode"
        if (requestKey == lastRequestKey) return
        lastRequestKey = requestKey

        _translationState.value = UiState.Loading   // update UI immediately on main thread

        viewModelScope.launch {
            // Repository call is a suspend fun — runs on IO thread inside the repository
            val result = repository.translate(trimmed, sourceLangCode, targetLangCode)
            _translationState.value = result        // post result back to main thread
        }
    }

    /**
     * Resets the translation state back to Idle and clears the last request cache.
     * Call this when the user clears the input field or taps a "Clear" button.
     */
    fun clearState() {
        lastRequestKey = ""
        _translationState.value = UiState.Idle
    }
}
