package com.uern.catalogofilmes.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class MovieSearchResponse(
    @SerializedName("Search") val search: List<MovieSummary>?,
    @SerializedName("Response") val response: String?,
    @SerializedName("Error") val error: String?
)

data class MovieSummary(
    @SerializedName("imdbID") val imdbId: String,
    @SerializedName("Title") val title: String,
    @SerializedName("Year") val year: String,
    @SerializedName("Poster") val poster: String
)

data class MovieDetailResponse(
    @SerializedName("imdbID") val imdbId: String = "",
    @SerializedName("Title") val title: String = "",
    @SerializedName("Year") val year: String = "",
    @SerializedName("Genre") val genre: String = "",
    @SerializedName("Director") val director: String = "",
    @SerializedName("Actors") val actors: String = "",
    @SerializedName("Plot") val plot: String = "",
    @SerializedName("imdbRating") val imdbRating: String = "",
    @SerializedName("Poster") val poster: String = "",
    @SerializedName("Response") val response: String = "False",
    @SerializedName("Error") val error: String? = null
)

interface OmdbApiService {
    @GET("/")
    suspend fun searchMovies(
        @Query("s") query: String,
        @Query("type") type: String = "movie",
        @Query("apikey") apiKey: String
    ): MovieSearchResponse

    @GET("/")
    suspend fun getMovieDetails(
        @Query("i") imdbId: String,
        @Query("plot") plot: String = "full",
        @Query("apikey") apiKey: String
    ): MovieDetailResponse
}

object RetrofitInstance {
    private const val BASE_URL = "https://www.omdbapi.com/"

    val api: OmdbApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OmdbApiService::class.java)
    }
}