
package com.example.advanceenglishdictionary.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.example.advanceenglishdictionary.databinding.ItemLanguageSpinnerBinding
import com.example.advanceenglishdictionary.models.LanguageTranslation

class LanguageSpinnerAdapter(
    context: Context,
    private val languages: List<LanguageTranslation>
) : ArrayAdapter<LanguageTranslation>(
    context,
    0,
    languages
) {

    private val inflater = LayoutInflater.from(context)

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {
        return createView(position, convertView, parent)
    }

    override fun getDropDownView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {
        return createView(position, convertView, parent)
    }

    private fun createView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {

        val binding = if (convertView == null) {
            ItemLanguageSpinnerBinding.inflate(inflater, parent, false)
        } else {
            ItemLanguageSpinnerBinding.bind(convertView)
        }

        val language = languages[position]

        binding.ivLanguageFlag.setImageResource(language.flagResId)
        binding.tvLanguageName.text = language.name

        return binding.root
    }
}
