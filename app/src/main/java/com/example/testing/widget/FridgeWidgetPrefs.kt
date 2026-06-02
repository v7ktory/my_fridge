package com.example.testing.widget

import android.content.Context
import androidx.core.content.edit

data class FridgeWidgetSnapshot(
    val productName: String?,
    val expirationDate: Long?
) {
    val hasProduct: Boolean = !productName.isNullOrBlank() && expirationDate != null
}

object FridgeWidgetPrefs {
    private const val PREFS_NAME = "fridge_widget_prefs"
    private const val KEY_PRODUCT_NAME = "product_name"
    private const val KEY_EXPIRATION_DATE = "expiration_date"

    fun save(context: Context, snapshot: FridgeWidgetSnapshot) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_PRODUCT_NAME, snapshot.productName)
            putLong(KEY_EXPIRATION_DATE, snapshot.expirationDate ?: -1L)
        }
    }

    fun read(context: Context): FridgeWidgetSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val expirationDate = prefs.getLong(KEY_EXPIRATION_DATE, -1L).takeIf { it >= 0L }
        return FridgeWidgetSnapshot(
            productName = prefs.getString(KEY_PRODUCT_NAME, null),
            expirationDate = expirationDate
        )
    }
}
