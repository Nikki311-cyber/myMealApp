package de.nikki.mymealapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import de.nikki.mymealapp.data.model.Product
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE")
    fun getAll(): Flow<List<Product>>

    // "zwiebel" findet auch "Zwiebel"
    @Query("SELECT * FROM products WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun findByName(name: String): Product?

    @Insert
    suspend fun insert(product: Product): Long
}