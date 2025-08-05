package com.example.assignment_2.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.assignment_2.databinding.MovieListBinding
import com.example.assignment_2.model.Movie

class MovieAdapter(
    private val movies: List<Movie>,
    private val onEditClick: (Movie) -> Unit,
    private val onDeleteClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    // ViewHolder holds the views for each movie item
    inner class MovieViewHolder(val binding: MovieListBinding) : RecyclerView.ViewHolder(binding.root)

    // Inflate the layout for each movie item
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = MovieListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MovieViewHolder(binding)
    }

    // Bind data to the views
    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.binding.apply {
            titleText.text = movie.title
            yearText.text = "Year: ${movie.year}"
            ratingText.text = "Rating: ${movie.criticsRating}"

            buttonEdit.setOnClickListener { onEditClick(movie) }
            buttonDelete.setOnClickListener { onDeleteClick(movie) }
        }
    }

    // Return total number of movies
    override fun getItemCount(): Int = movies.size
}
