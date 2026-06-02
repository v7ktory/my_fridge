package com.example.testing.presentation.screens.product_details

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.example.testing.domain.model.Product
import com.example.testing.domain.util.toReadableDate
import com.example.testing.presentation.components.AppTopBar
import com.example.testing.presentation.components.EmptyState
import com.example.testing.presentation.components.ErrorMessage
import com.example.testing.presentation.components.GlassSurface
import com.example.testing.presentation.components.StatusChip
import com.example.testing.presentation.components.formatQuantity
import com.example.testing.presentation.components.glassBackgroundColor

@Composable
fun ProductDetailsScreen(
    onBack: () -> Unit,
    onEditProduct: (Long) -> Unit,
    viewModel: ProductDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                ProductDetailsNavigationEvent.Back -> onBack()
                is ProductDetailsNavigationEvent.Edit -> onEditProduct(event.productId)
            }
        }
    }

    ProductDetailsContent(
        state = state,
        onBack = viewModel::onBackClicked,
        onEdit = viewModel::onEditClicked,
        onDelete = viewModel::onDeleteClicked,
        onAddToShoppingList = viewModel::onAddToShoppingListClicked
    )
}

@Composable
private fun ProductDetailsContent(
    state: ProductDetailsUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddToShoppingList: () -> Unit
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = "Карточка продукта",
                onBackClick = onBack
            )
        },
        containerColor = glassBackgroundColor()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            when {
                state.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                state.product == null -> EmptyState(
                    text = state.errorMessage ?: "Продукт не найден",
                    modifier = Modifier.align(Alignment.Center)
                )
                else -> ProductDetailsBody(
                    product = state.product,
                    message = state.message,
                    errorMessage = state.errorMessage,
                    onEdit = onEdit,
                    onDelete = onDelete,
                    onAddToShoppingList = onAddToShoppingList
                )
            }
        }
    }
}

@Composable
private fun ProductDetailsBody(
    product: Product,
    message: String?,
    errorMessage: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAddToShoppingList: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ProductImage(
            imageUri = product.imageUri,
            contentDescription = product.name
        )

        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = product.category.displayName,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusChip(product = product)
            }

            DetailLine(label = "Количество", value = "${product.quantity.formatQuantity()} ${product.unit}")
            DetailLine(label = "Дата покупки", value = product.purchaseDate.toReadableDate())
            DetailLine(label = "Срок годности", value = product.expirationDate.toReadableDate())
            DetailLine(label = "Осталось дней", value = product.daysUntilExpiration().toString())
            if (!product.note.isNullOrBlank()) {
                DetailLine(label = "Заметка", value = product.note)
            }
        }

        message?.let {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = MaterialTheme.shapes.large
            ) {
                Text(
                    text = it,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        errorMessage?.let { ErrorMessage(text = it) }

        Button(
            onClick = onAddToShoppingList,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large
        ) {
            Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = null)
            Text(text = "Добавить в список покупок", modifier = Modifier.padding(start = 8.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = null)
                Text(text = "Редактировать", modifier = Modifier.padding(start = 8.dp))
            }
            Button(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                Text(text = "Удалить", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun ProductImage(
    imageUri: String?,
    contentDescription: String
) {
    val safeUri = remember(imageUri) { imageUri?.trim()?.takeIf { it.isNotBlank() } }
    if (safeUri == null) return
    if (!safeUri.hasSupportedImageScheme()) {
        ImageErrorPlaceholder(imageUri = safeUri)
        return
    }

    val context = LocalContext.current
    val imageRequest = remember(context, safeUri) {
        ImageRequest.Builder(context)
            .data(safeUri)
            .crossfade(true)
            .build()
    }

    SubcomposeAsyncImage(
        model = imageRequest,
        contentDescription = contentDescription,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(MaterialTheme.shapes.extraLarge),
        contentScale = ContentScale.Crop,
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        },
        error = {
            ImageErrorPlaceholder(imageUri = safeUri)
        },
        success = {
            SubcomposeAsyncImageContent()
        }
    )
}

private fun String.hasSupportedImageScheme(): Boolean {
    val scheme = runCatching { Uri.parse(this).scheme?.lowercase() }.getOrNull()
    return scheme == null || scheme in supportedImageSchemes
}

private val supportedImageSchemes = setOf("http", "https", "content", "file", "android.resource")

@Composable
private fun ImageErrorPlaceholder(imageUri: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.BrokenImage,
                contentDescription = null
            )
            Text(
                text = "Не удалось загрузить изображение",
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = imageUri.take(80),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun DetailLine(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
