package com.example.tmdbapp.navigation

import kotlinx.serialization.Serializable

@Serializable
object Home

@Serializable
object Search

@Serializable
data class Detail(val movieId: Int)
