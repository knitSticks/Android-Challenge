package com.podium.technicalchallenge.common

data class MovieDetailResponse(
    val data: MovieDetailData
)

data class MovieDetailData(
    val movie: MovieDetail
)

data class MovieDetail(
    val id: Int,
    val title: String,
    val originalTitle: String,
    val originalLanguage: String,
    val overview: String,
    val popularity: Double,
    val posterPath: String?,
    val releaseDate: String,
    val voteAverage: Double,
    val voteCount: Int,
    val budget: Int,
    val runtime: Int,
    val genres: List<String>,
    val director: Director,
    val cast: List<Cast>
)

data class Director(
    val id: Int,
    val name: String
)

data class Cast(
    val profilePath: String?,
    val name: String,
    val character: String,
    val order: Int
)
