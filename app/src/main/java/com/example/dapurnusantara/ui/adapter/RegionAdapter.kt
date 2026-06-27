package com.example.dapurnusantara.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dapurnusantara.databinding.ItemRegionGridBinding

/**
 * Adapter for displaying region categories (Sumatera, Jawa, etc.).
 */
class RegionAdapter(
    private val regions: List<String>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<RegionAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemRegionGridBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(region: String) {
            // Set region initial character (e.g. 'S' for Sumatera)
            binding.tvRegionInitial.text = region.firstOrNull()?.toString() ?: ""
            binding.tvRegionName.text = region

            binding.root.setOnClickListener {
                onItemClick(region)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRegionGridBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(regions[position])
    }

    override fun getItemCount(): Int = regions.size
}
