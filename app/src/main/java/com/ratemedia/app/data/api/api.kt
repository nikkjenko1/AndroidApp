package com.ratemedia.app.data.api

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import com.ratemedia.app.data.model.*

interface ApiService {

    @POST("api/authapi/login")
    suspend fun login(@Body request: LoginRequest): retrofit2.Response<LoginResponse>

    @POST("api/authapi/register")
    suspend fun register(@Body request: RegisterRequest): retrofit2.Response<RegisterResponse>

    @POST("api/authapi/logout")
    suspend fun logout(): retrofit2.Response<MessageResponse>

    @GET("api/authapi/me")
    suspend fun getCurrentUser(): retrofit2.Response<User>

    @GET("api/moviesapi")
    suspend fun getMovies(
        @Query("search") search: String? = null,
        @Query("genreId") genreId: Int? = null,
        @Query("page") page: Int = 1
    ): retrofit2.Response<List<Movie>>

    @GET("api/moviesapi/{id}")
    suspend fun getMovieDetail(@Path("id") movieId: Int): retrofit2.Response<MovieDetail>

    @GET("api/moviesapi/{id}/userrating")
    suspend fun getUserRating(@Path("id") movieId: Int): retrofit2.Response<UserRating>

    @POST("api/moviesapi/{id}/rate")
    suspend fun rateMovie(@Path("id") movieId: Int, @Body request: RateRequest): retrofit2.Response<MessageResponse>

    @POST("api/moviesapi/{id}/comment")
    suspend fun addComment(@Path("id") movieId: Int, @Body request: CommentRequest): retrofit2.Response<Comment>

    @GET("api/genres")
    suspend fun getGenres(): retrofit2.Response<List<Genre>>

    companion object {
        private const val BASE_URL = "https://ratemedia-dudzd9fmg0axeda7.italynorth-01.azurewebsites.net/"

        fun create(context: Context): ApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(context))
                .addInterceptor(logging)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}