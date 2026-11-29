package com.example.dogbreeds.data.remote

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Query

data class BreedDto(
    val id: Int,
    val name: String,
    val temperament: String?,
    val origin: String?,
    @Json(name = "life_span") val lifeSpan: String?,
    val description: String?,
    @Json(name = "reference_image_id") val referenceImageId: String?,
    val image: ImageDto?
)

data class ImageDto(
    val url: String?
)

interface DogApiService {
    @GET("breeds")
    suspend fun getBreeds(): List<BreedDto>

    @GET("images/search")
    suspend fun getBreedImages(
        @Query("breed_ids") breedId: Int,
        @Query("limit") limit: Int = 20
    ): List<ImageDto>
}

class RemoteDataSource(private val api: DogApiService) {
    suspend fun fetchBreeds(): List<BreedDto> = api.getBreeds()
    suspend fun fetchGalleryImages(breedId: Int): List<String> =
        api.getBreedImages(breedId, 20).mapNotNull { it.url }
}
