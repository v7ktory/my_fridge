package com.example.testing.presentation.screens.products

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.example.testing.domain.model.ProductCategory
import com.example.testing.domain.model.ProductSortMode
import com.example.testing.presentation.components.AppTopBar
import com.example.testing.presentation.components.EmptyState
import com.example.testing.presentation.components.ErrorMessage
import com.example.testing.presentation.components.ProductCard
import com.example.testing.presentation.components.glassBackgroundColor
import com.example.testing.presentation.components.multilingualTextKeyboardOptions

@Composable
fun ProductsScreen(
    onOpenProductDetails: (Long) -> Unit,
    onOpenAddProduct: () -> Unit,
    onOpenShoppingList: () -> Unit,
    onOpenDishSuggestions: () -> Unit,
    onOpenFavorites: () -> Unit,
    viewModel: ProductsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                is ProductsNavigationEvent.OpenProductDetails -> onOpenProductDetails(event.productId)
                ProductsNavigationEvent.OpenAddProduct -> onOpenAddProduct()
                ProductsNavigationEvent.OpenShoppingList -> onOpenShoppingList()
                ProductsNavigationEvent.OpenDishSuggestions -> onOpenDishSuggestions()
            }
        }
    }

    ProductsContent(
        state = state,
        onEvent = viewModel::onEvent,
        onOpenFavorites = onOpenFavorites
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductsContent(
    state: ProductsUiState,
    onEvent: (ProductsEvent) -> Unit,
    onOpenFavorites: () -> Unit
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = "Мой холодильник",
                onFavoritesClick = onOpenFavorites,
                onDishSuggestionsClick = { onEvent(ProductsEvent.OnDishSuggestionsClicked) },
                onShoppingClick = { onEvent(ProductsEvent.OnShoppingListClicked) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onEvent(ProductsEvent.OnAddProductClicked) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Добавить продукт"
                )
            }
        },
        containerColor = glassBackgroundColor()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { onEvent(ProductsEvent.OnSearchQueryChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = multilingualTextKeyboardOptions(
                    imeAction = ImeAction.Search,
                    capitalization = KeyboardCapitalization.None
                ),
                label = { Text("Поиск") },
                placeholder = { Text("Название или заметка") },
                shape = MaterialTheme.shapes.large,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedCategory == null,
                    onClick = { onEvent(ProductsEvent.OnCategorySelected(null)) },
                    label = { Text("Все") },
                    shape = MaterialTheme.shapes.large
                )
                ProductCategory.entries.forEach { category ->
                    FilterChip(
                        selected = state.selectedCategory == category,
                        onClick = { onEvent(ProductsEvent.OnCategorySelected(category)) },
                        label = { Text(category.displayName) },
                        shape = MaterialTheme.shapes.large
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Sort,
                    contentDescription = null
                )
                ProductSortMode.entries.forEach { sortMode ->
                    FilterChip(
                        selected = state.sortMode == sortMode,
                        onClick = { onEvent(ProductsEvent.OnSortModeSelected(sortMode)) },
                        label = { Text(sortMode.displayName) },
                        shape = MaterialTheme.shapes.large
                    )
                }
            }

            state.errorMessage?.let { ErrorMessage(text = it) }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    state.products.isEmpty() -> EmptyState(
                        text = "Продуктов пока нет",
                        modifier = Modifier.align(Alignment.Center)
                    )
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 88.dp)
                    ) {
                        items(
                            items = state.products,
                            key = { it.id }
                        ) { product ->
                            ProductCard(
                                product = product,
                                onClick = { onEvent(ProductsEvent.OnProductClicked(product.id)) }
                            )
                        }
                    }
                }
            }
        }
    }
}
