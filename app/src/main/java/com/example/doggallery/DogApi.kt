package com.example.doggallery

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Query
data class PhotoDto(val url: String? = null)
data class BreedDto(
    val id: Int,
    val name: String,
    val temperament: String? = null,
    val origin: String? = null,
    @param:Json(name = "life_span") val lifeSpan: String? = null,
    val description: String? = null,
    @param:Json(name = "bred_for") val purpose: String? = null,
    val image: PhotoDto? = null,
    @param:Json(name = "reference_image_id") val ref: String? = null
)
interface DogApi {
    @GET("breeds")
    suspend fun breeds(): List<BreedDto>
    @GET("images/search")
    suspend fun photos(
        @Query("breed_ids") id: Int,
        @Query("limit") limit: Int = 20
    ): List<PhotoDto>
}
fun BreedDto.toEntity(): BreedEntity {
    val cover = image?.url?.takeIf { it.isNotBlank() }
        ?: ref?.let { "https://cdn2.thedogapi.com/images/$it.jpg" }
    return BreedEntity(
        id = id, name = name,
        temperament = temperament.orEmpty(),
        origin = origin, lifeSpan = lifeSpan.orEmpty(),
        description = description?.takeIf { it.isNotBlank() }
            ?: purpose?.let { "Назначение породы: $it" },
        imageUrl = cover.orEmpty()
    )
}