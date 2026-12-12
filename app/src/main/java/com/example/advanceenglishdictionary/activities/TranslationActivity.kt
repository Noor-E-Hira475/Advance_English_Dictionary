
package com.example.advanceenglishdictionary.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.example.advanceenglishdictionary.R
import com.example.advanceenglishdictionary.adapters.LanguageSpinnerAdapter
import com.example.advanceenglishdictionary.databinding.ActivityTranslationBinding
import com.example.advanceenglishdictionary.models.LanguageTranslation
import com.example.advanceenglishdictionary.repository.TranslationRepository
import com.example.advanceenglishdictionary.ui.state.UiState
import com.example.advanceenglishdictionary.viewmodel.TranslationViewModel
import com.example.advanceenglishdictionary.viewmodel.TranslationViewModelFactory
import java.util.Locale

class TranslationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTranslationBinding

    private val viewModel: TranslationViewModel by viewModels {
        TranslationViewModelFactory(TranslationRepository())
    }

    private lateinit var languages: List<LanguageTranslation>

    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false

    private val voiceInputLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == Activity.RESULT_OK) {

                val spokenText = result.data
                    ?.getStringArrayListExtra(
                        RecognizerIntent.EXTRA_RESULTS
                    )
                    ?.firstOrNull()

                if (!spokenText.isNullOrBlank()) {
                    binding.etInputText.setText(spokenText)
                    binding.etInputText.setSelection(spokenText.length)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTranslationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupLanguages()
        setupClickListeners()
        observeTranslation()

        textToSpeech = TextToSpeech(this) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
    }

    private fun setupToolbar() {
        // Add your toolbar title/back button setup here
        // according to your existing layout_toolbar.xml.
    }

    private fun setupLanguages() {

        languages = listOf(
            LanguageTranslation(
                "Arabic", "ar", "ar-SA",
                R.drawable.ic_flag_arabic
            ),
            LanguageTranslation(
                "Japanese", "ja", "ja-JP",
                R.drawable.ic_flag_japanese
            ),
            LanguageTranslation(
                "English", "en", "en-US",
                R.drawable.ic_flag_english
            ),
            LanguageTranslation(
                "French", "fr", "fr-FR",
                R.drawable.ic_flag_french
            ),
            LanguageTranslation(
                "German", "de", "de-DE",
                R.drawable.ic_flag_german
            ),
            LanguageTranslation(
                "Korean", "ko", "ko-KR",
                R.drawable.ic_flag_korean
            ),
            LanguageTranslation(
                "Portuguese", "pt", "pt-PT",
                R.drawable.ic_flag_portugese
            ),
            LanguageTranslation(
                "Russian", "ru", "ru-RU",
                R.drawable.ic_flag_russian
            ),
            LanguageTranslation(
                "Spanish", "es", "es-ES",
                R.drawable.ic_flag_spanish
            ),
            LanguageTranslation(
                "Urdu", "ur", "ur-PK",
                R.drawable.ic_flag_urdu
            )
        )

        val sourceAdapter = LanguageSpinnerAdapter(
            this,
            languages
        )

        val targetAdapter = LanguageSpinnerAdapter(
            this,
            languages
        )

        binding.spinnerSourceLanguage.adapter = sourceAdapter
        binding.spinnerTargetLanguage.adapter = targetAdapter

        // Default: English to Urdu
        binding.spinnerSourceLanguage.setSelection(2)
        binding.spinnerTargetLanguage.setSelection(9)
    }

    private fun setupClickListeners() {

        binding.btnTranslate.setOnClickListener {
            translateText()
        }

        binding.btnSwapLanguages.setOnClickListener {
            swapLanguages()
        }

        binding.btnVoiceInput.setOnClickListener {
            startVoiceInput()
        }

        binding.btnSpeakTranslation.setOnClickListener {
            speakTranslation()
        }

        binding.etInputText.doAfterTextChanged {
            binding.tvTranslationError.visibility = View.GONE
        }
    }

    private fun translateText() {

        val inputText = binding.etInputText.text.toString().trim()

        if (inputText.isBlank()) {
            showError(getString(R.string.please_enter_text))
            return
        }

        val sourceLanguage =
            binding.spinnerSourceLanguage.selectedItem as LanguageTranslation

        val targetLanguage =
            binding.spinnerTargetLanguage.selectedItem as LanguageTranslation

        if (sourceLanguage.code == targetLanguage.code) {
            showError(getString(R.string.select_different_languages))
            return
        }

        binding.tvTranslationError.visibility = View.GONE

        viewModel.translate(
            inputText,
            sourceLanguage.code,
            targetLanguage.code
        )
    }

    private fun swapLanguages() {

        val sourcePosition =
            binding.spinnerSourceLanguage.selectedItemPosition

        val targetPosition =
            binding.spinnerTargetLanguage.selectedItemPosition

        val inputText = binding.etInputText.text.toString()
        val translatedText = binding.tvTranslatedText.text.toString()

        binding.spinnerSourceLanguage.setSelection(targetPosition)
        binding.spinnerTargetLanguage.setSelection(sourcePosition)

        if (translatedText.isNotBlank() &&
            translatedText != getString(R.string.translation_placeholder)
        ) {
            binding.etInputText.setText(translatedText)
            binding.tvTranslatedText.text = inputText
        }

        binding.tvTranslationError.visibility = View.GONE
    }

    private fun startVoiceInput() {

        val sourceLanguage =
            binding.spinnerSourceLanguage.selectedItem as LanguageTranslation

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                sourceLanguage.locale
            )

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,
                sourceLanguage.locale
            )

            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                getString(R.string.speech_prompt)
            )
        }

        try {
            voiceInputLauncher.launch(intent)
        } catch (e: Exception) {
            showToast(getString(R.string.speech_not_available))
        }
    }

    private fun speakTranslation() {

        val translatedText =
            binding.tvTranslatedText.text.toString().trim()

        if (translatedText.isBlank() ||
            translatedText == getString(R.string.translation_placeholder)
        ) {
            showToast(getString(R.string.translate_first))
            return
        }

        if (!ttsReady) {
            showToast(getString(R.string.speech_not_ready))
            return
        }

        val targetLanguage =
            binding.spinnerTargetLanguage.selectedItem as LanguageTranslation

        val locale = Locale.forLanguageTag(targetLanguage.locale)

        val languageResult = textToSpeech?.setLanguage(locale)

        if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
            languageResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            showToast(getString(R.string.speech_not_supported))
            return
        }

        textToSpeech?.speak(
            translatedText,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "translation_speech"
        )
    }

    private fun observeTranslation() {

        viewModel.translationState.observe(this) { state ->

            when (state) {

                is UiState.Idle -> {
                    binding.progressTranslation.visibility = View.GONE
                }

                is UiState.Loading -> {
                    binding.progressTranslation.visibility = View.VISIBLE
                    binding.btnTranslate.isEnabled = false
                    binding.tvTranslationError.visibility = View.GONE
                }

                is UiState.Success -> {

                    binding.progressTranslation.visibility = View.GONE
                    binding.btnTranslate.isEnabled = true

                    binding.tvTranslatedText.text =
                        state.data.responseData.translatedText

                    binding.tvTranslationError.visibility = View.GONE
                }

                is UiState.Error -> {

                    binding.progressTranslation.visibility = View.GONE
                    binding.btnTranslate.isEnabled = true

                    showError(state.message)
                }
            }
        }
    }

    private fun showError(message: String) {
        binding.tvTranslationError.text = message
        binding.tvTranslationError.visibility = View.VISIBLE
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null

        super.onDestroy()
    }
}
