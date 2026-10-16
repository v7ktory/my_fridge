package com.example.testing.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.testing.data.local.entity.FavoriteDishEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDishDao {
    @Query("SELECT * FROM favorite_dishes ORDER BY savedAt DESC, payload ASC")
    fun observeFavorites(): Flow<List<FavoriteDishEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(dish: FavoriteDishEntity)

    @Query("DELETE FROM favorite_dishes WHERE payload = :payload")
    suspend fun delete(payload: String)
}
