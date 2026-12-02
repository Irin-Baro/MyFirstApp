package com.example.myapplication.domain

data class AppDomain(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val isInWishlist: Boolean = false
)