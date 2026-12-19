
package com.example.advanceenglishdictionary.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.advanceenglishdictionary.R
import com.example.advanceenglishdictionary.adapters.FeatureAdapter
import com.example.advanceenglishdictionary.databinding.ActivityMainBinding
import com.example.advanceenglishdictionary.models.Feature

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private lateinit var featureAdapter: FeatureAdapter

    private val featureList = listOf(

        Feature("Word Detail", R.drawable.ic_word_detail),

        Feature("Sentence of the Day", R.drawable.ic_sentence),

        Feature("Common Expressions", R.drawable.ic_expressions),

        Feature("Confused Words", R.drawable.ic_confused_words),

        Feature("Online Dictionary", R.drawable.ic_online_dictionary),

        Feature("Offline Dictionary", R.drawable.ic_offline_dictionary),

        Feature("Translation", R.drawable.ic_translation),

        Feature("Quotes", R.drawable.ic_quotes),

        Feature("Idioms", R.drawable.ic_idioms),

        Feature("Common Phrases", R.drawable.ic_common_phrases),

        Feature("Conversation", R.drawable.ic_conversation),

        Feature("Quiz", R.drawable.ic_quiz),

        Feature("Thesaurus", R.drawable.ic_thesaurus),

        Feature("Useful Phrases", R.drawable.ic_useful_phrases)

    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
    }

    private fun setupToolbar() {
        binding.toolbar.title = "Advance English Dictionary"
    }

    private fun setupRecyclerView() {

        featureAdapter = FeatureAdapter(featureList) { feature ->

            when (feature.title) {

                "Word Detail" -> {
                    startActivity(
                        Intent(this, WordDetailActivity::class.java)
                    )
                }

                "Sentence of the Day" -> {
                    startActivity(
                        Intent(this, SentenceOfDayActivity::class.java)
                    )
                }

                "Common Expressions" -> {
                    startActivity(
                        Intent(this, CommonExpressionsActivity::class.java)
                    )
                }

                "Confused Words" -> {
                    startActivity(
                        Intent(this, ConfusedWordsActivity::class.java)
                    )
                }

                "Online Dictionary" -> {
                    startActivity(
                        Intent(this, OnlineDictionaryActivity::class.java)
                    )
                }

                "Offline Dictionary" -> {
                    startActivity(
                        Intent(this, DictionaryActivity::class.java)
                    )
                }

                "Translation" -> {
                    startActivity(
                        Intent(this, TranslationActivity::class.java)
                    )
                }

                "Quotes" -> {
                    startActivity(
                        Intent(this, QuotesActivity::class.java)
                    )
                }

                "Idioms" -> {
                    startActivity(
                        Intent(this, IdiomsActivity::class.java)
                    )
                }

                "Common Phrases" -> {
                    startActivity(
                        Intent(this, CommonPhrasesActivity::class.java)
                    )
                }

                "Conversation" -> {
                    startActivity(
                        Intent(this, ConversationActivity::class.java)
                    )
                }

                "Quiz" -> {
                    startActivity(
                        Intent(this, QuizActivity::class.java)
                    )
                }

                "Thesaurus" -> {
                    startActivity(
                        Intent(this, ThesaurusActivity::class.java)
                    )
                }

                "Useful Phrases" -> {
                    startActivity(
                        Intent(this, UsefulPhrasesActivity::class.java)
                    )
                }
            }
        }

        binding.featureRecyclerView.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            adapter = featureAdapter
            setHasFixedSize(true)
        }
    }
}
