package com.podium.technicalchallenge.common

data class MovieResponse(
    val data: Movies
)

data class Movies(
    val movies: List<MovieEntity>
)

data class MovieEntity(
    val id: Int,
    val title: String,
    val releaseDate: String,
    val genres: List<String>,
    val voteAverage: Double
)
