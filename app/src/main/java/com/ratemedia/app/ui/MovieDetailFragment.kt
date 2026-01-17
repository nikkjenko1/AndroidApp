package com.ratemedia.app.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.ratemedia.app.R
import com.ratemedia.app.data.model.Comment
import com.ratemedia.app.data.model.MovieDetail
import com.ratemedia.app.data.repository.RateMediaRepository
import com.ratemedia.app.databinding.FragmentMovieDetailBinding
import com.ratemedia.app.ui.adapter.CommentsAdapter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MovieDetailFragment : Fragment() {

    private var _binding: FragmentMovieDetailBinding?= null
    private val binding get() = _binding!!

    private val args: MovieDetailFragmentArgs by navArgs()
    private lateinit var repository: RateMediaRepository
    private lateinit var commentsAdapter: CommentsAdapter

    private var movieDetail: MovieDetail? = null
    private var currentUserRating: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMovieDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = RateMediaRepository(requireContext())
        setupRecyclerView()
        setupListeners()
        loadMovieDetails()
    }

    private fun setupRecyclerView() {
        commentsAdapter = CommentsAdapter(
            onDeleteClick = { comment ->
                deleteComment(comment.id)
            },
            currentUserName = repository.getUserName()
        )
        binding.rvComments.adapter = commentsAdapter
    }

    private fun setupListeners() {
        binding.spinnerRating.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedRating = position
                if (selectedRating != currentUserRating) {
                    rateMovie(selectedRating)
                }
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
        binding.btnSubmitComment.setOnClickListener {
            val content = binding.etComment.text.toString().trim()
            if (content.isNotEmpty()) {
                addComment(content)
            } else {
                Toast.makeText(requireContext(), "Ne mores nic komentirat", Toast.LENGTH_SHORT).show()
            }
        }

        binding.swipeRefresh.setOnRefreshListener {
            loadMovieDetails()
        }
    }

    private fun loadMovieDetails() {
        showLoading(true)

        lifecycleScope.launch {
            val result = repository.getMovieDetail(args.movieId)

            result.onSuccess { detail ->
                movieDetail = detail
                displayMovieDetails(detail)
                loadUserRating()
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    "Napaka pri nalaganju: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }

            showLoading(false)
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun loadUserRating() {
        lifecycleScope.launch {
            val result = repository.getUserRating(args.movieId)

            result.onSuccess { userRating ->
                currentUserRating = if (userRating.hasRating) userRating.value else 0
                updateRatingSpinner()
            }.onFailure {
                currentUserRating = 0
                updateRatingSpinner()
            }
        }
    }

    private fun displayMovieDetails(detail: MovieDetail) {
        binding.apply {
            tvTitle.text = detail.title
            tvYear.text = detail.year.toString()

            if (!detail.posterUrl.isNullOrEmpty()) {
                Glide.with(requireContext())
                    .load(detail.posterUrl)
                    .placeholder(R.drawable.ic_movie_placeholder)
                    .error(R.drawable.ic_movie_placeholder)
                    .into(ivPoster)
            }

            if (detail.genres.isNotEmpty()) {
                tvGenres.text = detail.genres.joinToString(", ") { it.name }
                tvGenres.visibility = View.VISIBLE
            } else {
                tvGenres.visibility = View.GONE
            }

            if (detail.imdbRating != null) {
                tvImdbRating.text = "IMDb: ${String.format("%.1f", detail.imdbRating)}"
                tvImdbRating.visibility = View.VISIBLE
            } else {
                tvImdbRating.visibility = View.GONE
            }

            tvAverageRating.text = String.format("%.1f", detail.averageRating)
            tvRatingsCount.text = "${detail.ratingsCount} ocen"

            if (!detail.description.isNullOrEmpty()) {
                tvDescription.text = detail.description
                tvDescription.visibility = View.VISIBLE
            } else {
                tvDescription.visibility = View.GONE
            }

            if (!detail.director.isNullOrEmpty()) {
                tvDirector.text = "Režiser: ${detail.director}"
                tvDirector.visibility = View.VISIBLE
            } else {
                tvDirector.visibility = View.GONE
            }

            if (!detail.actors.isNullOrEmpty()) {
                tvActors.text = "Igralci: ${detail.actors}"
                tvActors.visibility = View.VISIBLE
            } else {
                tvActors.visibility = View.GONE
            }

            tvCommentsCount.text = "Komentarji (${detail.comments.size})"
            commentsAdapter.submitList(detail.comments)

            if (repository.isLoggedIn()) {
                layoutCommentInput.visibility = View.VISIBLE
                layoutLoginPrompt.visibility = View.GONE
                layoutRatingSection.visibility = View.VISIBLE
            } else {
                layoutCommentInput.visibility = View.GONE
                layoutLoginPrompt.visibility = View.VISIBLE
                layoutRatingSection.visibility = View.GONE
            }
        }
    }

    private fun updateRatingSpinner() {
        val ratings = listOf("-- Izbriši oceno --") + (1..10).map { it.toString() }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, ratings)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerRating.adapter = adapter
        binding.spinnerRating.setSelection(currentUserRating)
        if (currentUserRating > 0) {
            binding.tvCurrentRating.text = "Tvoja ocena: $currentUserRating"
            binding.tvCurrentRating.visibility = View.VISIBLE
        } else {
            binding.tvCurrentRating.visibility = View.GONE
        }
    }

    private fun rateMovie(rating: Int) {
        lifecycleScope.launch {
            val result = repository.rateMovie(args.movieId, rating)
            result.onSuccess { message ->
                currentUserRating = rating
                updateRatingSpinner()
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                loadMovieDetails()
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    "Napaka pri ocenjevanju: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
                binding.spinnerRating.setSelection(currentUserRating)
            }
        }
    }

    private fun addComment(content: String) {
        binding.btnSubmitComment.isEnabled = false

        lifecycleScope.launch {
            val result = repository.addComment(args.movieId, content)
            result.onSuccess { comment ->
                binding.etComment.text?.clear()
                Toast.makeText(requireContext(), "Komentar objavljen", Toast.LENGTH_SHORT).show()
                val currentComments = commentsAdapter.currentList.toMutableList()
                currentComments.add(0, comment)
                commentsAdapter.submitList(currentComments)
                binding.tvCommentsCount.text = "Komentarji (${currentComments.size})"
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    "Napaka pri objavi komentarja: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }

            binding.btnSubmitComment.isEnabled = true
        }
    }

    private fun deleteComment(commentId: Int) {
        Toast.makeText(requireContext(), "Brisanje komentarjev še ni implementirano", Toast.LENGTH_SHORT).show()
    }

    private fun showLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.scrollView.visibility = if (loading) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}