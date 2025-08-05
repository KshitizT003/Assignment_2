package com.example.assignment_2

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.assignment_2.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Setting up view binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Handling padding for system UI (like status bar)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Get Firebase Auth instance
        auth = FirebaseAuth.getInstance()

        // If user is already logged in, go to movie list screen
        // Otherwise, go to login screen
        val currentUser = auth.currentUser
        if (currentUser != null) {
            startActivity(Intent(this, MovieListActivity::class.java))
        } else {
            startActivity(Intent(this, Login::class.java))
        }

        // Closes this activity so user can't come back to it
        finish()
    }
}
