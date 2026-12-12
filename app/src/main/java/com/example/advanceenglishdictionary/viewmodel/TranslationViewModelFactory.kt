package com.example.advanceenglishdictionary.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.advanceenglishdictionary.repository.TranslationRepository

// ════════════════════════════════════════════════════════════════
//  TranslationViewModelFactory
//
//  Android's ViewModelProvider cannot call constructors with
//  arguments by default. This factory tells it HOW to create
//  TranslationViewModel by passing the repository in.
//
//  HOW TO USE (in an Activity):
//
//    private val viewModel: TranslationViewModel by viewModels {
//        TranslationViewModelFactory(TranslationRepository())
//    }
//
//  Or manually (without the `by viewModels` delegate):
//
//    val factory = TranslationViewModelFactory(TranslationRepository())
//    val viewModel = ViewModelProvider(this, factory)[TranslationViewModel::class.java]
// ════════════════════════════════════════════════════════════════

class TranslationViewModelFactory(
    private val repository: TranslationRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TranslationViewModel::class.java)) {
            return TranslationViewModel(repository) as T
        }
        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}. " +
            "Expected TranslationViewModel."
        )
    }
}
