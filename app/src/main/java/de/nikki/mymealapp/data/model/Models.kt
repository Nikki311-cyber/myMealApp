package de.nikki.mymealapp.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: Category,
    val defaultUnit: MeasureUnit
)

@Entity(tableName = "recipes", indices = [Index(value = ["name"], unique = true)])
data class Recipe(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: RecipeType = RecipeType.MAIN,
    val includesSide: Boolean = false,      // braucht keine Beilage, z. B. Lasagne, Chilli
    val includesSauce: Boolean = false,     //z.B. Lendentopf, Gulasch
    val category: RecipeCategory = RecipeCategory.SONSTIGES,
    val instructions: String = "",
    val sourceUrl: String? = null           // z. B. Chefkoch-Link, darf leer sein
)

// Beilagen können selbst keine Beilage oder Soße "mitbringen"
fun Recipe.normalized(): Recipe =
    if (type == RecipeType.MAIN) this
    else copy(includesSide = false, includesSauce = false)

@Entity(
    tableName = "recipe_ingredients",
    foreignKeys = [
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE   // Rezept gelöscht -> Zutaten weg
        ),
        ForeignKey(
            entity = Product::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.RESTRICT  // Artikel in Benutzung -> nicht löschbar
        )
    ],
    indices = [Index("recipeId"), Index("productId")]
)
data class RecipeIngredient(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: Long,              // gehört zu welchem Rezept?
    val productId: Long,             // welcher Artikel?
    val amount: Double,
    val unit: MeasureUnit
)

@Entity(
    tableName = "pantry_items",
    foreignKeys = [
        ForeignKey(
            entity = Product::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("productId")]
)
data class PantryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val amount: Double,
    val unit: MeasureUnit,
    val isStaple: Boolean = false,   // Grundvorrat wie Salz oder Öl
    val bestBefore: LocalDate? = null
)

@Entity(
    tableName = "meal_plan_entries",
    foreignKeys = [
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["id"],
            childColumns = ["mainRecipeId"],
            onDelete = ForeignKey.SET_NULL  // Rezept gelöscht -> Platz wird leer
        ),
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["id"],
            childColumns = ["sideRecipeId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["date", "mealType"], unique = true), //pro Tag nur 1x Mittag, 1x Abend
        Index("mainRecipeId"),
        Index("sideRecipeId")
    ]
)
data class MealPlanEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    val mealType: MealType,
    val persons: Int,
    val mainRecipeId: Long? = null,   // leer = noch nichts geplant
    val sideRecipeId: Long? = null,
    val withSauce: Boolean = false,  // nur Erinnerung - keine Zutaten
    val note: String? = null         // z. B. "Essen bei Mama"
)

@Entity(
    tableName = "shopping_list_items",
    foreignKeys = [
        ForeignKey(
            entity = Product::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("productId")]
)
data class ShoppingListItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val amount: Double,
    val unit: MeasureUnit,
    val isChecked: Boolean = false
)

@Entity(
    tableName = "side_suggestions",
    primaryKeys = ["mainRecipeId", "sideRecipeId"],
    foreignKeys = [
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["id"],
            childColumns = ["mainRecipeId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["id"],
            childColumns = ["sideRecipeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sideRecipeId")]
)
data class SideSuggestion(      // "zu Schnitzel passen gut: Pommes", eine Zeile pro Kombination
    val mainRecipeId: Long,
    val sideRecipeId: Long
)