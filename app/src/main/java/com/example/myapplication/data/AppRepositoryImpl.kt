package com.example.myapplication.data

import com.example.myapplication.data.database.AppDetailsDao
import com.example.myapplication.data.database.AppEntity
import com.example.myapplication.data.network.ApiService
import com.example.myapplication.data.network.CatalogResponse
import com.example.myapplication.domain.AppDomain
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AppRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val appDetailsDao: AppDetailsDao // <-- Добавили Dao для работы с БД
) : AppRepository {

    override fun getApps(): Flow<List<AppDomain>> = flow {
        val response: List<CatalogResponse> = apiService.getCatalog()

        // Сохраняем данные из сети в базу (чтобы потом можно было следить за вишлистом)
        response.forEach { dto ->
            appDetailsDao.insertAppDetails(
                AppEntity(
                    id = dto.id,
                    name = dto.name,
                    description = dto.description,
                    category = dto.category,
                    isInWishlist = false // По умолчанию при загрузке
                )
            )
        }

        val domainApps = response.map { dto ->
            AppDomain(
                id = dto.id,
                name = dto.name,
                description = dto.description,
                category = dto.category
            )
        }
        emit(domainApps)
    }.catch { e ->
        emit(emptyList())
    }

    // Новый метод: следим за изменениями в БД
    override fun observeAppDetails(id: String): Flow<AppDomain> {
        return appDetailsDao.getAppDetails(id).map { entity ->
            AppDomain(
                id = entity.id,
                name = entity.name,
                description = entity.description,
                category = entity.category,
                isInWishlist = entity.isInWishlist
            )
        }
    }

    // Новый метод: переключаем вишлист
    override suspend fun toggleWishlist(id: String) {
        val currentEntity = appDetailsDao.getAppDetails(id).first()
        appDetailsDao.updateWishlistStatus(id, !currentEntity.isInWishlist)
    }

    // Существующие методы
    override suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float> {
        val ratings = mutableMapOf<String, Float>()
        for (id in ids) {
            val rating = apiService.getRating(id)
            ratings[id] = rating
        }
        return ratings
    }

    override suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float> = coroutineScope {
        ids.map { id ->
            async {
                id to apiService.getRating(id)
            }
        }.awaitAll().toMap()
    }
}