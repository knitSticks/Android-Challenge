package com.podium.technicalchallenge.common.network.queries

object Queries {
    fun getMoviesQuery() =
"""
    query GetMoviesQuery {
  movies {
    id
    title
    releaseDate
    genres
    voteAverage
  }
}
"""

    fun getMovieQuery(id: Int) =
"""
    query GetMovieQuery {
  movie(id: $id) {
    id
    title
    originalTitle
    originalLanguage
    overview
    popularity
    posterPath
    releaseDate
    voteAverage
    voteCount
    budget
    runtime
    genres
    director {
      id
      name
    }
    cast {
      profilePath
      name
      character
      order
    }
  }
}
"""
}
