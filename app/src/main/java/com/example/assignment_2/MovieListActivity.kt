package com.example.assignment_2

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.assignment_2.adapter.MovieAdapter
import com.example.assignment_2.databinding.ActivityMovieListBinding
import com.example.assignment_2.model.Movie
import com.google.firebase.firestore.FirebaseFirestore

class MovieListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMovieListBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: MovieAdapter
    private val movieList = mutableListOf<Movie>()

    // Launcher for CRUDMovieActivity to get result and refresh list
    private val crudMovieLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            Toast.makeText(this, "Movie list updated", Toast.LENGTH_SHORT).show()
            fetchMovies() // Refresh movies on return
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMovieListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Adjusting layout for system UI (status bar, nav bar)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = FirebaseFirestore.getInstance()

        // Initialize adapter with edit and delete handlers
        adapter = MovieAdapter(
            movieList,
            onEditClick = { movie ->
                val intent = Intent(this, CRUDMovieActivity::class.java)
                intent.putExtra("MOVIE_ID", movie.id)
                crudMovieLauncher.launch(intent)  // Launch with result launcher
            },
            onDeleteClick = { movie ->
                db.collection("movies").document(movie.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Movie deleted", Toast.LENGTH_SHORT).show()
                        fetchMovies()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Failed to delete movie", Toast.LENGTH_SHORT).show()
                    }
            }
        )

        // RecyclerView setup
        binding.recyclerViewMovies.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewMovies.adapter = adapter

        // Add movie button opens CRUDMovieActivity for adding new movie
        binding.addMovieButton.setOnClickListener {
            val intent = Intent(this, CRUDMovieActivity::class.java)
            crudMovieLauncher.launch(intent)  // Launch with result launcher
        }

        // Load movie list initially
        fetchMovies()
    }

    private fun fetchMovies() {
        db.collection("movies")
            .limit(20)
            .get()
            .addOnSuccessListener { result ->
                movieList.clear()
                for (document in result) {
                    val movie = document.toObject(Movie::class.java).copy(id = document.id)
                    movieList.add(movie)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load movies", Toast.LENGTH_SHORT).show()
            }
    }
}
