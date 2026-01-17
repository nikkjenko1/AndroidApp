package com.ratemedia.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.ratemedia.app.data.api.ApiService
import com.ratemedia.app.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RateMediaRepository(context: Context) {

    private val apiService = ApiService.create(context)
    private val prefs: SharedPreferences =
        context.getSharedPreferences("RateMediaPrefs", Context.MODE_PRIVATE)

    suspend fun login(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.login(LoginRequest(email, password, true))
            if (response.isSuccessful && response.body() != null) {
                val loginResponse = response.body()!!
                saveToken(loginResponse.token)
                saveUser(loginResponse.user)
                Result.success(loginResponse.user)
            } else {
                Result.failure(Exception("Login failed: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            apiService.logout()
            clearUser()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMovies(
        search: String? = null,
        genreId: Int? = null,
        page: Int = 1
    ): Result<List<Movie>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getMovies(search, genreId, page)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Napaka nalaganja filmov"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMovieDetail(movieId: Int): Result<MovieDetail> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getMovieDetail(movieId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Napaka nalaganja detajlov filma"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserRating(movieId: Int): Result<UserRating> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getUserRating(movieId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Napaka nalaganja ratinga"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun rateMovie(movieId: Int, rating: Int): Result<String> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.rateMovie(movieId, RateRequest(rating))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                Result.failure(Exception("Ni bilo mogoce raitati filma"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addComment(movieId: Int, content: String): Result<Comment> =
        withContext(Dispatchers.IO) {
            try {
                val response = apiService.addComment(movieId, CommentRequest(content))
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Napaka pri nalaganju komentarja"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun saveToken(token: String) {
        prefs.edit().putString("token", token).apply()
    }

    private fun saveUser(user: User) {
        prefs.edit().apply {
            putString("userId", user.id)
            putString("userName", user.userName)
            putString("userEmail", user.email)
            putBoolean("isLoggedIn", true)
            apply()
        }
    }

    private fun clearUser() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean("isLoggedIn", false)
    }

    fun getUserName(): String? {
        return prefs.getString("userName", null)
    }
}