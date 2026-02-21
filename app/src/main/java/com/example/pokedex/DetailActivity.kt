package com.example.pokedex

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil.load
import com.example.pokedex.api.PokeApiService
import com.example.pokedex.api.PokemonDetail
import com.example.pokedex.databinding.ActivityDetailBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private val apiService by lazy { PokeApiService.create() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val pokemonName = intent.getStringExtra("POKEMON_NAME") ?: return
        
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = pokemonName.uppercase()
        }

        fetchPokemonDetails(pokemonName)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun fetchPokemonDetails(name: String) {
        binding.detailProgressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val details = apiService.getPokemonDetails(name)
                displayDetails(details)
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Erro ao carregar detalhes: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.detailProgressBar.visibility = View.GONE
            }
        }
    }

    private fun displayDetails(details: PokemonDetail) {
        binding.tvDetailName.text = details.name
        binding.ivDetailPokemon.load(details.sprites.other.officialArtwork.frontDefault)
        binding.tvWeight.text = "${details.weight / 10.0} kg"
        binding.tvHeight.text = "${details.height / 10.0} m"

        // Types
        binding.cgTypes.removeAllViews()
        details.types.forEach { typeEntry ->
            val chip = Chip(this).apply {
                text = typeEntry.type.name
                isClickable = false
                isCheckable = false
            }
            binding.cgTypes.addView(chip)
        }

        // Stats
        binding.llStats.removeAllViews()
        details.stats.forEach { statEntry ->
            val statView = layoutInflater.inflate(android.R.layout.simple_list_item_2, binding.llStats, false)
            val titleText = statView.findViewById<TextView>(android.R.id.text1)
            val valueText = statView.findViewById<TextView>(android.R.id.text2)
            
            titleText.text = statEntry.stat.name.uppercase()
            valueText.text = statEntry.baseStat.toString()
            
            // Add a simple linear progress indicator mock (using a View)
            val progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 200
                progress = statEntry.baseStat
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    20
                ).apply { setMargins(0, 0, 0, 16) }
            }
            
            binding.llStats.addView(statView)
            binding.llStats.addView(progressBar)
        }
    }
}
