package com.example.pokedex

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.pokedex.api.PokemonBrief
import com.example.pokedex.databinding.ItemSnapSlotBinding

class SnapAdapter(
    private val pokemonList: List<PokemonBrief>,
    private val savedPhotos: Map<String, String>,
    private val onItemClick: (PokemonBrief) -> Unit
) : RecyclerView.Adapter<SnapAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemSnapSlotBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSnapSlotBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val pokemon = pokemonList[position]
        val savedUri = savedPhotos[pokemon.name]

        holder.binding.tvSnapName.text = pokemon.name
        
        if (savedUri != null) {
            holder.binding.ivSnapPhoto.load(Uri.parse(savedUri))
            holder.binding.ivSnapPhoto.alpha = 1.0f
            holder.binding.tvSnapStatus.text = "CAPTURADO!"
            holder.binding.tvSnapStatus.setTextColor(0xFF4CAF50.toInt())
        } else {
            holder.binding.ivSnapPhoto.load(pokemon.getImageUrl())
            holder.binding.ivSnapPhoto.alpha = 0.3f
            holder.binding.tvSnapStatus.text = "Vazio - Clique para Snap"
            holder.binding.tvSnapStatus.setTextColor(0xFF888888.toInt())
        }

        holder.itemView.setOnClickListener {
            onItemClick(pokemon)
        }
    }

    override fun getItemCount(): Int = pokemonList.size
}
