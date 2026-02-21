package com.example.pokedex

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.pokedex.api.PokeApiService
import com.example.pokedex.api.PokemonBrief
import com.example.pokedex.databinding.ActivityGalleryBinding
import kotlinx.coroutines.launch

class GalleryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGalleryBinding
    private val apiService by lazy { PokeApiService.create() }
    private var selectedPokemonName: String? = null
    
    private val sharedPrefs by lazy { getSharedPreferences("PokeSnapPrefs", Context.MODE_PRIVATE) }

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageUri: Uri? = result.data?.data
            val pokemonName = selectedPokemonName
            if (imageUri != null && pokemonName != null) {
                // Fix: Take persistable URI permissions so it works after app restart
                val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                contentResolver.takePersistableUriPermission(imageUri, takeFlags)
                
                savePhoto(pokemonName, imageUri.toString())
                loadGallery() // Refresh list
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGalleryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Galeria Snap"
        }

        loadGallery()
    }

    private fun loadGallery() {
        binding.galleryProgressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val response = apiService.getPokemonList()
                setupRecyclerView(response.results)
            } catch (e: Exception) {
                Toast.makeText(this@GalleryActivity, "Erro: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.galleryProgressBar.visibility = View.GONE
            }
        }
    }

    private fun setupRecyclerView(list: List<PokemonBrief>) {
        val savedPhotos = sharedPrefs.all as Map<String, String>
        val adapter = SnapAdapter(list, savedPhotos) { pokemon ->
            selectedPokemonName = pokemon.name
            openImagePicker()
        }
        binding.rvSnapSlots.layoutManager = GridLayoutManager(this, 2)
        binding.rvSnapSlots.adapter = adapter
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
        }
        pickImageLauncher.launch(intent)
    }

    private fun savePhoto(pokemonName: String, uri: String) {
        sharedPrefs.edit().putString(pokemonName, uri).apply()
        Toast.makeText(this, "$pokemonName capturado!", Toast.LENGTH_SHORT).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
