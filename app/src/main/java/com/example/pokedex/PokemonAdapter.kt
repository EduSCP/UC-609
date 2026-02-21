package com.example.pokedex

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.pokedex.api.PokemonBrief
import com.example.pokedex.databinding.ItemPokemonBinding

class PokemonAdapter(
    private var pokemonList: List<PokemonBrief>,
    private val onItemClick: (PokemonBrief) -> Unit
) : RecyclerView.Adapter<PokemonAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemPokemonBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPokemonBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val pokemon = pokemonList[position]
        val id = pokemon.url.trimEnd('/').split('/').last().padStart(3, '0')
        
        holder.binding.tvName.text = pokemon.name
        holder.binding.tvId.text = "#$id"
        holder.binding.ivPokemon.load(pokemon.getImageUrl())

        holder.itemView.setOnClickListener {
            onItemClick(pokemon)
        }
    }

    override fun getItemCount(): Int = pokemonList.size

    fun updateList(newList: List<PokemonBrief>) {
        pokemonList = newList
        notifyDataSetChanged()
    }
}
