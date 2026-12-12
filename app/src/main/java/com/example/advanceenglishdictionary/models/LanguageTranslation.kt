package com.example.advanceenglishdictionary.models

data class LanguageTranslation(
    val name: String,
    val code: String,
    val locale: String,
    val flagResId: Int
)