package com.example.assignment_2

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.assignment_2.databinding.ActivityCrudmovieBinding
import com.example.assignment_2.model.Movie
import com.google.firebase.firestore.FirebaseFirestore

class CRUDMovieActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCrudmovieBinding
    private lateinit var db: FirebaseFirestore

    private var movieId: String? = null  // If null, we're adding a new movie; if not, we're editing

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCrudmovieBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()

        // Checks if user is editing an existing movie
        movieId = intent.getStringExtra("MOVIE_ID")
        if (movieId != null) {
            loadMovieData(movieId!!)
            binding.buttonSubmit.text = "Update Movie"
            binding.textTitle.text = "Edit Movie"
        } else {
            binding.buttonSubmit.text = "Add Movie"
            binding.textTitle.text = "Add New Movie"
        }

        // When submit button is clicked
        binding.buttonSubmit.setOnClickListener {
            val title = binding.editTitle.text.toString().trim()
            val year = binding.editYear.text.toString().trim()
            val rating = binding.editRating.text.toString().trim()

            // Checks if any field is empty
            if (title.isEmpty() || year.isEmpty() || rating.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val movie = Movie(title = title, year = year, criticsRating = rating)

            if (movieId != null) {
                // Update existing movie
                db.collection("movies").document(movieId!!)
                    .set(movie)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Movie updated", Toast.LENGTH_SHORT).show()
                        setResult(Activity.RESULT_OK)  // Notify calling activity
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
                    }
            } else {
                // Adds new movie
                db.collection("movies")
                    .add(movie)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Movie added", Toast.LENGTH_SHORT).show()
                        setResult(Activity.RESULT_OK)
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Failed to add movie", Toast.LENGTH_SHORT).show()
                    }
            }
        }

        // When cancel button is clicked
        binding.buttonCancel.setOnClickListener {
            finish()
        }
    }

    // Loads movie details if we're editing
    private fun loadMovieData(id: String) {
        db.collection("movies").document(id)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val movie = document.toObject(Movie::class.java)
                    if (movie != null) {
                        binding.editTitle.setText(movie.title)
                        binding.editYear.setText(movie.year)
                        binding.editRating.setText(movie.criticsRating)
                    }
                }
            }
    }
}
