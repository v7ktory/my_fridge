package com.example.testing.presentation.screens.shopping_list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.testing.presentation.components.AppTopBar
import com.example.testing.presentation.components.EmptyState
import com.example.testing.presentation.components.ErrorMessage
import com.example.testing.presentation.components.ShoppingItemRow
import com.example.testing.presentation.components.glassBackgroundColor
import com.example.testing.presentation.components.multilingualTextKeyboardOptions

@Composable
fun ShoppingListScreen(
    onBack: () -> Unit,
    viewModel: ShoppingListViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Список покупок",
                onBackClick = onBack
            )
        },
        containerColor = glassBackgroundColor()
    ) { innerPadding ->
        ShoppingListContent(
            state = state,
            onEvent = viewModel::onEvent,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
internal fun ShoppingListContent(
    state: ShoppingListUiState,
    onEvent: (ShoppingListEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = state.newName,
            onValueChange = { onEvent(ShoppingListEvent.OnNameChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Что купить") },
            keyboardOptions = multilingualTextKeyboardOptions(
                imeAction = ImeAction.Next,
                capitalization = KeyboardCapitalization.Sentences
            ),
            shape = MaterialTheme.shapes.large,
            singleLine = true
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = state.newQuantity,
                onValueChange = { onEvent(ShoppingListEvent.OnQuantityChanged(it)) },
                modifier = Modifier.weight(1f),
                label = { Text("Кол-во") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = MaterialTheme.shapes.large,
                singleLine = true
            )
            OutlinedTextField(
                value = state.newUnit,
                onValueChange = { onEvent(ShoppingListEvent.OnUnitChanged(it)) },
                modifier = Modifier.weight(1f),
                label = { Text("Ед.") },
                keyboardOptions = multilingualTextKeyboardOptions(
                    imeAction = ImeAction.Done,
                    capitalization = KeyboardCapitalization.None
                ),
                shape = MaterialTheme.shapes.large,
                singleLine = true
            )
        }
        Button(
            onClick = { onEvent(ShoppingListEvent.OnAddClicked) },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null)
            Text(text = "Добавить", modifier = Modifier.padding(start = 8.dp))
        }

        state.errorMessage?.let { ErrorMessage(text = it) }

        if (state.items.any { it.isBought }) {
            OutlinedButton(
                onClick = { onEvent(ShoppingListEvent.OnDeleteBoughtClicked) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(imageVector = Icons.Default.CleaningServices, contentDescription = null)
                Text(text = "Удалить купленные", modifier = Modifier.padding(start = 8.dp))
            }
        }

        Text(
            text = "Покупки",
            style = MaterialTheme.typography.titleMedium
        )
        HorizontalDivider()

        when {
            state.isLoading -> Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
            }
            state.items.isEmpty() -> EmptyState(text = "Список покупок пуст")
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(
                    items = state.items,
                    key = { it.id }
                ) { item ->
                    ShoppingItemRow(
                        item = item,
                        onBoughtChanged = { checked ->
                            onEvent(ShoppingListEvent.OnBoughtChanged(item, checked))
                        },
                        onDeleteClick = {
                            onEvent(ShoppingListEvent.OnDeleteClicked(item))
                        }
                    )
                }
            }
        }
    }
}
