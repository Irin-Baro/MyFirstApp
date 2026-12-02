package com.example.myapplication.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDetailsDao {
    // Получить приложение по ID (возвращает Flow для автоматического обновления)
    @Query("SELECT * FROM app_details WHERE id = :id")
    fun getAppDetails(id: String): Flow<AppEntity>

    // Вставить или обновить приложение (нужно для сохранения данных из сети)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppDetails(app: AppEntity)

    // Обновить статус вишлиста
    @Query("UPDATE app_details SET isInWishlist = :isInWishlist WHERE id = :id")
    suspend fun updateWishlistStatus(id: String, isInWishlist: Boolean)
}