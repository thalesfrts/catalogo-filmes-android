package com.uern.catalogofilmes.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uern.catalogofilmes.data.local.AppDatabase
import com.uern.catalogofilmes.data.local.FavoriteMovie
import com.uern.catalogofilmes.data.remote.MovieDetailResponse
import com.uern.catalogofilmes.data.remote.MovieSummary
import com.uern.catalogofilmes.data.remote.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MovieViewModel(application: Application) : AndroidViewModel(application) {

    // Substitui pela tua chave ativada da OMDb API
    private val apiKey = "e7b42fe4"

    private val favoriteDao = AppDatabase.getDatabase(application).favoriteMovieDao()

    private val _movies = MutableStateFlow<List<MovieSummary>>(emptyList())
    val movies: StateFlow<List<MovieSummary>> = _movies.asStateFlow()

    private val _selectedMovie = MutableStateFlow<MovieDetailResponse?>(null)
    val selectedMovie: StateFlow<MovieDetailResponse?> = _selectedMovie.asStateFlow()

    private val _favorites = MutableStateFlow<List<FavoriteMovie>>(emptyList())
    val favorites: StateFlow<List<FavoriteMovie>> = _favorites.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        observeFavorites()
        searchMovies("Batman")
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            favoriteDao.getAllFavorites().collect { list ->
                _favorites.value = list
            }
        }
    }

    fun searchMovies(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.searchMovies(query = cleanQuery, apiKey = apiKey)
                }
                if (response.response == "True" && !response.search.isNullOrEmpty()) {
                    _movies.value = response.search
                } else {
                    _movies.value = emptyList()
                    _errorMessage.value = response.error ?: "Nenhum filme encontrado."
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao consultar a API: ${e.localizedMessage ?: "verifica a ligação à internet"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMovieDetails(imdbId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _selectedMovie.value = null
            try {
                val details = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getMovieDetails(imdbId = imdbId, apiKey = apiKey)
                }
                if (details.response == "True") {
                    _selectedMovie.value = details
                } else {
                    _errorMessage.value = details.error ?: "Não foi possível carregar os detalhes."
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao carregar detalhes: ${e.localizedMessage ?: "tenta novamente"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleFavorite(movie: MovieDetailResponse) {
        viewModelScope.launch {
            val isAlreadyFavorite = _favorites.value.any { it.imdbId == movie.imdbId }
            withContext(Dispatchers.IO) {
                if (isAlreadyFavorite) {
                    favoriteDao.deleteById(movie.imdbId)
                } else {
                    favoriteDao.insert(
                        FavoriteMovie(
                            imdbId = movie.imdbId,
                            title = movie.title,
                            year = movie.year,
                            genre = movie.genre,
                            plot = movie.plot,
                            rating = movie.imdbRating,
                            poster = movie.poster
                        )
                    )
                }
            }
        }
    }

    fun removeFavorite(imdbId: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                favoriteDao.deleteById(imdbId)
            }
        }
    }
}