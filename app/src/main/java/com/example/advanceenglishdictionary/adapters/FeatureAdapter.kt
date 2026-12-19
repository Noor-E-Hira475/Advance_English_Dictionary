
package com.example.advanceenglishdictionary.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.advanceenglishdictionary.models.Feature
import com.example.advanceenglishdictionary.databinding.ItemFeatureBinding

class FeatureAdapter(
    private val featureList: List<Feature>,
    private val onItemClick: (Feature) -> Unit
) : RecyclerView.Adapter<FeatureAdapter.FeatureViewHolder>() {

    inner class FeatureViewHolder(
        val binding: ItemFeatureBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FeatureViewHolder {

        val binding = ItemFeatureBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return FeatureViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: FeatureViewHolder,
        position: Int
    ) {
        val feature = featureList[position]

        holder.binding.featureTitle.text = feature.title
        holder.binding.featureIcon.setImageResource(feature.icon)

        holder.binding.root.setOnClickListener {
            onItemClick(feature)
        }
    }

    override fun getItemCount(): Int {
        return featureList.size
    }
}
