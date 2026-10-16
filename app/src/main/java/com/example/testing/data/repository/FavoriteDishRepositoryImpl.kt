package com.example.testing.data.repository

import com.example.testing.data.local.dao.FavoriteDishDao
import com.example.testing.data.local.entity.FavoriteDishEntity
import com.example.testing.domain.model.DishSuggestion
import com.example.testing.domain.repository.FavoriteDishRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.map
import org.json.JSONArray

class FavoriteDishRepositoryImpl @Inject constructor(
    private val dao: FavoriteDishDao
) : FavoriteDishRepository {
    override fun observeFavorites() = dao.observeFavorites().map { entities ->
        entities.map { entity ->
            val data = JSONArray(entity.payload)
            DishSuggestion(
                title = data.getString(0),
                usedProducts = data.getJSONArray(1).strings(),
                missingProducts = data.getJSONArray(2).strings(),
                timeMinutes = data.getInt(3),
                description = data.getString(4)
            )
        }
    }

    override suspend fun setFavorite(dish: DishSuggestion, favorite: Boolean) {
        // Fixed field order makes identical suggestions share a key, while keeping
        // different recipes with the same title independent. JSON preserves punctuation.
        val payload = JSONArray().put(dish.title)
            .put(JSONArray(dish.usedProducts)).put(JSONArray(dish.missingProducts))
            .put(dish.timeMinutes).put(dish.description).toString()
        if (favorite) dao.insert(FavoriteDishEntity(payload, System.currentTimeMillis()))
        else dao.delete(payload)
    }

    private fun JSONArray.strings() = List(length()) { getString(it) }
}
