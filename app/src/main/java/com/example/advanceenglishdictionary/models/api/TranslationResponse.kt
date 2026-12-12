package com.example.advanceenglishdictionary.models.api

import com.google.gson.annotations.SerializedName

// ════════════════════════════════════════════════════════════════
//  These data classes mirror the ACTUAL JSON returned by the
//  MyMemory Translation API (verified from two real responses).
//
//  Example URL:
//    https://api.mymemory.translated.net/get?q=Hello&langpair=en|ur&mt=1
//
//  IMPORTANT — responseStatus is inconsistent in this API:
//    Success  → "responseStatus": 200   (JSON number / Int)
//    Error    → "responseStatus": "403" (JSON string / String)
//  We use Any? + the isSuccess helper property to handle both safely.
//
//  IMPORTANT — matches field is inconsistent in this API:
//    With results    → "matches": [ {...}, {...} ]  (JSON array)
//    Without results → "matches": ""               (empty string)
//  We skip this field entirely to avoid Gson crashes — we don't need it.
//
//  HOW TO USE (from an Activity or ViewModel):
//    val response = TranslationRetrofitClient.apiService.translate("Hello", "en|ur")
//    val body = response.body()
//    if (body?.isSuccess == true) {
//        val text = body.responseData.translatedText
//    }
// ════════════════════════════════════════════════════════════════


/** Top-level wrapper returned by the MyMemory Translation API. */
data class TranslationResponse(

    /** Contains the actual translated text and confidence score. */
    @SerializedName("responseData")
    val responseData: TranslationData,

    /**
     * Status from the API — intentionally Any? because the API is inconsistent:
     *   Success → 200  (JSON number, Gson reads it as Double)
     *   Error   → "403" (JSON string)
     * Use the [isSuccess] helper instead of reading this directly.
     */
    @SerializedName("responseStatus")
    val responseStatus: Any?,

    /** Human-readable detail — empty string on success, error message on failure. */
    @SerializedName("responseDetails")
    val responseDetails: String?,

    /** True if the free daily quota has been used up, null if not applicable. */
    @SerializedName("quotaFinished")
    val quotaFinished: Boolean?,

    /** True if machine translation is supported for this language pair. */
    @SerializedName("mtLangSupported")
    val mtLangSupported: Boolean?,

    /** ID of the responder/translation engine used, null if not available. */
    @SerializedName("responderId")
    val responderId: String?,

    /** Exception code if something went wrong on the API side, null otherwise. */
    @SerializedName("exception_code")
    val exceptionCode: String?

    // NOTE: "matches" field intentionally excluded — it is a JSON Array on success
    // but an empty String "" on failure, which causes a Gson crash. We don't need it.
) {
    /**
     * Safe way to check if the translation succeeded.
     * Handles both Int (200) and String ("200") from the inconsistent API.
     *
     * Usage:  if (body.isSuccess) { use body.responseData.translatedText }
     */
    val isSuccess: Boolean
        get() = when (responseStatus) {
            is Double -> responseStatus == 200.0   // Gson parses JSON numbers as Double
            is String -> responseStatus == "200"
            else      -> false
        }
}


/** Holds the translated text and confidence score from the API. */
data class TranslationData(

    /** The translated text in the target language. */
    @SerializedName("translatedText")
    val translatedText: String,

    /**
     * Confidence score from 0.0 to 1.0.
     * 1.0 = exact match in translation memory | lower = machine-translated.
     * Null-safe because it may be absent in error responses.
     */
    @SerializedName("match")
    val match: Double?
)
