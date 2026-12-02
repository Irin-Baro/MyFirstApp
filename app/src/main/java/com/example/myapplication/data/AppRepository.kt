package com.example.myapplication.data

import com.example.myapplication.domain.AppDomain
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    fun getApps(): Flow<List<AppDomain>>

    // Эти два метода должны быть здесь
    fun observeAppDetails(id: String): Flow<AppDomain>
    suspend fun toggleWishlist(id: String)

    // Существующие методы
    suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float>
    suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float>
}