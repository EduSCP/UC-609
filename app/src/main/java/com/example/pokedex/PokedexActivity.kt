package com.example.pokedex

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pokedex.api.PokeApiService
import com.example.pokedex.api.PokemonBrief
import com.example.pokedex.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class PokedexActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: PokemonAdapter
    private var allPokemon = listOf<PokemonBrief>()
    private val apiService by lazy { PokeApiService.create() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearch()
        setupButtons()
        
        supportActionBar?.title = "PokeSnap"
        
        fetchPokemon()
    }

    private fun setupRecyclerView() {
        adapter = PokemonAdapter(emptyList()) { pokemon ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra("POKEMON_NAME", pokemon.name)
            }
            startActivity(intent)
        }
        binding.rvPokemon.layoutManager = LinearLayoutManager(this)
        binding.rvPokemon.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterPokemon(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupButtons() {
        binding.btnGallery.setOnClickListener {
            startActivity(Intent(this, GalleryActivity::class.java))
        }
    }

    private fun fetchPokemon() {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val response = apiService.getPokemonList()
                allPokemon = response.results
                adapter.updateList(allPokemon)
            } catch (e: Exception) {
                Toast.makeText(this@PokedexActivity, "Erro ao carregar lista: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun filterPokemon(query: String) {
        val filtered = if (query.isEmpty()) {
            allPokemon
        } else {
            allPokemon.filter { it.name.contains(query, ignoreCase = true) }
        }
        adapter.updateList(filtered)
    }
}
