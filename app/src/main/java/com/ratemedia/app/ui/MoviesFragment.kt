package com.ratemedia.app.ui
import androidx.navigation.fragment.findNavController
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.ratemedia.app.data.model.Movie
import com.ratemedia.app.data.repository.RateMediaRepository
import com.ratemedia.app.databinding.FragmentMoviesBinding
import com.ratemedia.app.ui.adapter.MoviesAdapter
import com.ratemedia.app.ui.fragments.MovieDetailFragment
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MoviesFragment : Fragment() {

    private var _binding: FragmentMoviesBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: RateMediaRepository
    private lateinit var adapter: MoviesAdapter

    private var searchJob: Job? = null
    private var currentSearch: String? = null
    private var currentPage = 1
    private var isLoading = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoviesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = RateMediaRepository(requireContext())
        setupRecyclerView()
        setupSearch()
        setupSwipeRefresh()

        loadMovies()
    }

    private fun setupRecyclerView() {
        adapter = MoviesAdapter { movie ->
            openMovieDetail(movie)
        }

        binding.recyclerViewMovies.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = this@MoviesFragment.adapter
        }
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                searchMovies(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                searchJob?.cancel()
                searchJob = lifecycleScope.launch {
                    delay(500)
                    searchMovies(newText)
                }
                return true
            }
        })
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            refreshMovies()
        }
    }

    fun refreshMovies() {
        currentPage = 1
        currentSearch = null
        binding.searchView.setQuery("", false)
        loadMovies()
    }

    private fun searchMovies(query: String?) {
        currentPage = 1
        currentSearch = if (query.isNullOrBlank()) null else query
        loadMovies()
    }

    private fun loadMovies() {
        if (isLoading) return

        isLoading = true
        showLoading(true)

        lifecycleScope.launch {
            val result = repository.getMovies(
                search = currentSearch,
                page = currentPage
            )

            isLoading = false
            showLoading(false)
            binding.swipeRefresh.isRefreshing = false

            result.onSuccess { movies ->
                displayMovies(movies)
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    "Napaka: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun displayMovies(movies: List<Movie>) {
        if (movies.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.recyclerViewMovies.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.recyclerViewMovies.visibility = View.VISIBLE
            adapter.submitList(movies)
        }
    }

    private fun showLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun openMovieDetail(movie: Movie) {
        val action = MoviesFragmentDirections.actionMoviesFragmentToMovieDetailFragment(
            movieId = movie.id
        )
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}