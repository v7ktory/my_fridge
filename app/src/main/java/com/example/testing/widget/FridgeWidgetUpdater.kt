package com.example.testing.widget

import android.content.Context
import com.example.testing.domain.model.Product
import androidx.glance.appwidget.updateAll

object FridgeWidgetUpdater {
    suspend fun updateSnapshot(context: Context, products: List<Product>) {
        val nearest = products.minByOrNull { it.expirationDate }
        FridgeWidgetPrefs.save(
            context = context,
            snapshot = FridgeWidgetSnapshot(
                productName = nearest?.name,
                expirationDate = nearest?.expirationDate
            )
        )
        FridgeAppWidget().updateAll(context)
    }
}
