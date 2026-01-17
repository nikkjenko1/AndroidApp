package com.ratemedia.app.data.model

import com.google.gson.annotations.SerializedName

data class Movie(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("year") val year: Int,
    @SerializedName("director") val director: String?,
    @SerializedName("actors") val actors: String?,
    @SerializedName("posterUrl") val posterUrl: String?,
    @SerializedName("imdbRating") val imdbRating: Double?,
    @SerializedName("genres") val genres: List<Genre>,
    @SerializedName("averageRating") val averageRating: Double,
    @SerializedName("ratingsCount") val ratingsCount: Int
)

data class MovieDetail(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("year") val year: Int,
    @SerializedName("director") val director: String?,
    @SerializedName("actors") val actors: String?,
    @SerializedName("posterUrl") val posterUrl: String?,
    @SerializedName("imdbRating") val imdbRating: Double?,
    @SerializedName("genres") val genres: List<Genre>,
    @SerializedName("averageRating") val averageRating: Double,
    @SerializedName("ratingsCount") val ratingsCount: Int,
    @SerializedName("comments") val comments: List<Comment>
)

data class Genre(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String
)

data class Comment(
    @SerializedName("id") val id: Int,
    @SerializedName("content") val content: String,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("userName") val userName: String
)

data class User(
    @SerializedName("id") val id: String,
    @SerializedName("userName") val userName: String,
    @SerializedName("email") val email: String,
    @SerializedName("bio") val bio: String?
)

data class UserRating(
    @SerializedName("hasRating") val hasRating: Boolean,
    @SerializedName("value") val value: Int
)

data class LoginRequest(
    val email: String,
    val password: String,
    val rememberMe: Boolean = true
)

data class LoginResponse(
    val token: String,
    val user: User
)

data class RegisterResponse(
    val message: String,
    val user: User
)

data class RegisterRequest(
    val userName: String,
    val email: String,
    val password: String,
    val confirmPassword: String
)

data class RateRequest(
    val value: Int
)

data class CommentRequest(
    val content: String
)

data class AuthResponse(
    @SerializedName("message") val message: String,
    @SerializedName("user") val user: User
)

data class MessageResponse(
    @SerializedName("message") val message: String
)

data class RateResponse(
    @SerializedName("message") val message: String,
    @SerializedName("value") val value: Int?
)

data class ErrorResponse(
    @SerializedName("message") val message: String,
    @SerializedName("errors") val errors: List<String>?
)