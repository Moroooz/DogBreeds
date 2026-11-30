package com.example.dogbreeds.data

import com.example.dogbreeds.data.local.BreedEntity
import com.example.dogbreeds.data.local.LocalDataSource
import com.example.dogbreeds.data.remote.RemoteDataSource
import kotlinx.coroutines.flow.Flow

class BreedRepository(
    private val remote: RemoteDataSource,
    private val local: LocalDataSource
) {
    fun getBreedsStream(): Flow<List<BreedEntity>> = local.observeAllBreeds()
    fun getFavoritesStream(): Flow<List<BreedEntity>> = local.observeFavorites()
    fun getBreedByIdStream(id: Int): Flow<BreedEntity?> = local.observeBreed(id)

    suspend fun refreshBreeds(): Result<Unit> = runCatching {
        val dtos = remote.fetchBreeds()
        val entities = dtos.map { dto ->
            val fallbackImg = dto.referenceImageId?.let {
                "https://thedogapi.com"
            } ?: ""
            BreedEntity(
                id = dto.id,
                name = dto.name,
                temperament = dto.temperament ?: "Не указан",
                origin = dto.origin,
                lifeSpan = dto.lifeSpan ?: "Неизвестно",
                description = dto.description,
                imageUrl = dto.image?.url ?: fallbackImg,
                isFavorite = false
            )
        }
        local.saveBreedsPreservingFavorites(entities)
    }

    suspend fun getBreedGallery(breedId: Int, mainImageUrl: String): List<String> {
        return runCatching {
            val images = remote.fetchGalleryImages(breedId)
            images.ifEmpty { listOfNotNull(mainImageUrl.takeIf { it.isNotBlank() }) }
        }.getOrDefault(listOfNotNull(mainImageUrl.takeIf { it.isNotBlank() }))
    }

    suspend fun toggleFavorite(breed: BreedEntity) {
        local.toggleFavorite(breed.id, breed.isFavorite)
    }
}
