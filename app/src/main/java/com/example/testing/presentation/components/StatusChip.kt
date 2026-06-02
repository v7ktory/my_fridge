package com.example.testing.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.testing.domain.model.Product
import com.example.testing.domain.model.ProductStatus
import com.example.testing.domain.model.status

@Composable
fun StatusChip(
    product: Product,
    modifier: Modifier = Modifier
) {
    val status = product.status()
    val color = when (status) {
        ProductStatus.FRESH -> MaterialTheme.colorScheme.primaryContainer
        ProductStatus.EXPIRING_SOON -> MaterialTheme.colorScheme.tertiaryContainer
        ProductStatus.EXPIRED -> MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = when (status) {
        ProductStatus.FRESH -> MaterialTheme.colorScheme.onPrimaryContainer
        ProductStatus.EXPIRING_SOON -> MaterialTheme.colorScheme.onTertiaryContainer
        ProductStatus.EXPIRED -> MaterialTheme.colorScheme.onErrorContainer
    }
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.86f),
        contentColor = contentColor,
        shape = MaterialTheme.shapes.large
    ) {
        Text(
            text = status.title,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}
