package com.example.testing.favorites

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.testing.data.local.database.FridgeDatabase
import com.example.testing.data.repository.FavoriteDishRepositoryImpl
import com.example.testing.domain.model.DishSuggestion
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavoriteDishesTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "favorites-test.db"
    private var database: FridgeDatabase? = null
    private val dish = DishSuggestion(
        title = "Омлет «Домашний»",
        usedProducts = listOf("Яйца, 2 шт.", "Молоко\n100 мл"),
        missingProducts = listOf("Сыр \"Российский\""),
        timeMinutes = 15,
        description = "Смешать ингредиенты.\nПриготовить омлет."
    )

    private fun open(): FavoriteDishRepositoryImpl {
        val db = Room.databaseBuilder(context, FridgeDatabase::class.java, databaseName)
            .addMigrations(FridgeDatabase.MIGRATION_1_2).build()
        database = db
        return FavoriteDishRepositoryImpl(db.favoriteDishDao())
    }

    @After
    fun cleanup() {
        database?.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun favoritesSurviveReopeningAndPreserveAllFields() = runBlocking {
        val repository = open()
        assertTrue(repository.observeFavorites().first().isEmpty())
        repository.setFavorite(dish, true)
        database!!.close()
        val reopened = open()
        assertEquals(listOf(dish), reopened.observeFavorites().first())
        reopened.setFavorite(dish, false)
        assertTrue(reopened.observeFavorites().first().isEmpty())
    }

    @Test
    fun duplicateSaveIsIgnoredButSameTitleRecipesRemainIndependent() = runBlocking {
        val repository = open()
        val variant = dish.copy(description = "Другой рецепт", missingProducts = emptyList())
        repository.setFavorite(dish, true)
        repository.setFavorite(dish, true)
        assertEquals(1, repository.observeFavorites().first().size)
        repository.setFavorite(variant, true)
        assertEquals(setOf(dish, variant), repository.observeFavorites().first().toSet())
        repository.setFavorite(dish, false)
        repository.setFavorite(dish, false)
        assertEquals(listOf(variant), repository.observeFavorites().first())
    }

    @Test
    fun migrationFromVersionOnePreservesProductsAndShoppingItems() = runBlocking {
        context.deleteDatabase(databaseName)
        val path = context.getDatabasePath(databaseName)
        path.parentFile!!.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(path, null).use { old ->
            old.execSQL("CREATE TABLE products (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, category TEXT NOT NULL, quantity REAL NOT NULL, unit TEXT NOT NULL, purchaseDate INTEGER NOT NULL, expirationDate INTEGER NOT NULL, imageUri TEXT, note TEXT)")
            old.execSQL("CREATE TABLE shopping_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, quantity REAL, unit TEXT, isBought INTEGER NOT NULL)")
            old.execSQL("INSERT INTO products VALUES (1, 'Молоко', 'DAIRY', 1.0, 'л', 1, 2, NULL, 'Сохранить')")
            old.execSQL("INSERT INTO shopping_items VALUES (1, 'Хлеб', 2.0, 'шт', 0)")
            old.version = 1
        }
        val repository = open()
        assertTrue(repository.observeFavorites().first().isEmpty())
        val products = database!!.productDao().getAllProducts()
        assertEquals(1, products.size)
        assertEquals("Молоко", products.single().name)
        assertEquals("Сохранить", products.single().note)
        val shopping = database!!.shoppingItemDao().observeShoppingItems().first()
        assertEquals("Хлеб", shopping.single().name)
        assertEquals(2.0, shopping.single().quantity!!, 0.0)
        repository.setFavorite(dish, true)
        assertEquals(listOf(dish), repository.observeFavorites().first())
    }
}
