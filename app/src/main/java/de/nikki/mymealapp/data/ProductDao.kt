package de.nikki.mymealapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import de.nikki.mymealapp.data.model.Product
import kotlinx.coroutines.flow.Flow

data class ProductWithUsage(
    @Embedded val product: Product,
    val usageCount: Int
)

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE")
    fun getAll(): Flow<List<Product>>

    // "zwiebel" findet auch "Zwiebel"
    @Query("SELECT * FROM products WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun findByName(name: String): Product?

    @Insert
    suspend fun insert(product: Product): Long

    @Query(
        """
            SELECT p.*, COUNT(DISTINCT ri.recipeId) AS usageCount
            FROM products p
            LEFT JOIN recipe_ingredients ri ON ri.productId = p.id
            GROUP BY p.id
            ORDER BY p.name COLLATE NOCASE
        """
    )
    fun getAllWithUsage(): Flow<List<ProductWithUsage>>

    @Update
    suspend fun update(product: Product)

    @Delete
    suspend fun delete(product: Product)
}