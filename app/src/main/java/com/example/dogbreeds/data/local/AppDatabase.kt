package com.example.dogbreeds.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Database(entities = [BreedEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun breedDao(): BreedDao
}

class LocalDataSource(private val dao: BreedDao) {
    fun observeAllBreeds(): Flow<List<BreedEntity>> = dao.getAllBreeds()
    fun observeFavorites(): Flow<List<BreedEntity>> = dao.getFavoriteBreeds()
    fun observeBreed(id: Int): Flow<BreedEntity?> = dao.getBreedById(id)

    suspend fun saveBreedsPreservingFavorites(newBreeds: List<BreedEntity>) {
        val favIds = dao.getFavoriteIds().toSet()
        val merged = newBreeds.map { it.copy(isFavorite = it.id in favIds) }
        dao.insertAll(merged)
    }

    suspend fun toggleFavorite(id: Int, currentStatus: Boolean) {
        dao.updateFavorite(id, !currentStatus)
    }
}
