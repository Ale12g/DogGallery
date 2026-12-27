package com.example.doggallery

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
class RemoteDataSource(private val api: DogApi) {
    suspend fun catalog() = api.breeds().map { it.toEntity() }
    suspend fun gallery(id: Int) = api.photos(id)
        .mapNotNull { it.url }
        .filter { it.isNotBlank() }
        .distinct()
}
class LocalDataSource(private val dao: BreedDao) {
    val breeds = dao.observe()
    suspend fun save(rows: List<BreedEntity>) = dao.sync(rows)
    suspend fun toggle(id: Int) = dao.toggle(id)
}
class BreedRepository(
    private val local: LocalDataSource,
    private val remote: RemoteDataSource
) {
    val breeds = local.breeds
    suspend fun refresh() = withContext(Dispatchers.IO) {
        val rows = remote.catalog()
        if (rows.isNotEmpty()) local.save(rows)
    }
    suspend fun toggle(id: Int) = local.toggle(id)
    suspend fun photos(id: Int) = remote.gallery(id)
}