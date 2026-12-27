package com.example.doggallery
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Entity(tableName = "breeds")
data class BreedEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val temperament: String,
    val origin: String?,
    val lifeSpan: String,
    val description: String?,
    val imageUrl: String,
    val isFavorite: Boolean = false
)
@Dao
interface BreedDao {
    @Query("SELECT * FROM breeds ORDER BY name")
    fun observe(): Flow<List<BreedEntity>>
    @Query("UPDATE breeds SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggle(id: Int)
    @Query("SELECT id FROM breeds WHERE isFavorite = 1")
    suspend fun favoriteIds(): List<Int>
    @Query("DELETE FROM breeds WHERE isFavorite = 0")
    suspend fun clearOrdinary()
    @Upsert
    suspend fun put(rows: List<BreedEntity>)
    @Transaction
    suspend fun sync(rows: List<BreedEntity>) {
        val saved = favoriteIds().toSet()
        clearOrdinary()
        put(rows.map { it.copy(isFavorite = it.id in saved) })
    }
}
@Database(entities = [BreedEntity::class], version = 1, exportSchema = false)
abstract class BreedsDb : RoomDatabase() {
    abstract fun breeds(): BreedDao
}