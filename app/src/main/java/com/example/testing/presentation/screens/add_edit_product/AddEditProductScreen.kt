package com.example.testing.presentation.screens.add_edit_product

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.testing.presentation.components.AppTopBar
import com.example.testing.presentation.components.CategoryDropdown
import com.example.testing.presentation.components.ErrorMessage
import com.example.testing.presentation.components.glassBackgroundColor
import com.example.testing.presentation.components.multilingualTextKeyboardOptions
import com.example.testing.presentation.util.copyProductImageToAppStorage
import kotlinx.coroutines.launch

@Composable
fun AddEditProductScreen(
    onBack: () -> Unit,
    viewModel: AddEditProductViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                AddEditProductNavigationEvent.Back -> onBack()
            }
        }
    }

    AddEditProductContent(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack
    )
}

@Composable
private fun AddEditProductContent(
    state: AddEditProductUiState,
    onEvent: (AddEditProductEvent) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var imagePickerError by remember { mutableStateOf<String?>(null) }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val storedUri = copyProductImageToAppStorage(context, uri)
            if (storedUri == null) {
                imagePickerError = "Не удалось сохранить выбранное фото"
            } else {
                imagePickerError = null
                onEvent(AddEditProductEvent.OnImageUriChanged(storedUri))
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (state.isEditing) "Редактировать продукт" else "Добавить продукт",
                onBackClick = onBack
            )
        },
        containerColor = glassBackgroundColor()
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                state.validationError?.let { ErrorMessage(text = it) }
                imagePickerError?.let { ErrorMessage(text = it) }

                OutlinedTextField(
                    value = state.name,
                    onValueChange = { onEvent(AddEditProductEvent.OnNameChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Название") },
                    keyboardOptions = multilingualTextKeyboardOptions(
                        imeAction = ImeAction.Next,
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                    shape = MaterialTheme.shapes.large,
                    singleLine = true
                )

                Text(
                    text = "Категория",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CategoryDropdown(
                    selectedCategory = state.category,
                    onCategorySelected = { onEvent(AddEditProductEvent.OnCategoryChanged(it)) }
                )

                OutlinedTextField(
                    value = state.quantity,
                    onValueChange = { onEvent(AddEditProductEvent.OnQuantityChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Количество") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = MaterialTheme.shapes.large,
                    singleLine = true
                )
                OutlinedTextField(
                    value = state.unit,
                    onValueChange = { onEvent(AddEditProductEvent.OnUnitChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Единица измерения") },
                    keyboardOptions = multilingualTextKeyboardOptions(
                        imeAction = ImeAction.Next,
                        capitalization = KeyboardCapitalization.None
                    ),
                    shape = MaterialTheme.shapes.large,
                    singleLine = true
                )
                OutlinedTextField(
                    value = state.purchaseDate,
                    onValueChange = { onEvent(AddEditProductEvent.OnPurchaseDateChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Дата покупки dd.MM.yyyy") },
                    shape = MaterialTheme.shapes.large,
                    singleLine = true
                )
                OutlinedTextField(
                    value = state.expirationDate,
                    onValueChange = { onEvent(AddEditProductEvent.OnExpirationDateChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Срок годности dd.MM.yyyy") },
                    shape = MaterialTheme.shapes.large,
                    singleLine = true
                )
                ProductPhotoPicker(
                    imageUri = state.imageUri,
                    onPickClick = {
                        imagePickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemoveClick = {
                        imagePickerError = null
                        onEvent(AddEditProductEvent.OnImageUriChanged(""))
                    }
                )
                OutlinedTextField(
                    value = state.note,
                    onValueChange = { onEvent(AddEditProductEvent.OnNoteChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Заметка") },
                    keyboardOptions = multilingualTextKeyboardOptions(
                        imeAction = ImeAction.Default,
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                    shape = MaterialTheme.shapes.large,
                    minLines = 3
                )

                Button(
                    onClick = { onEvent(AddEditProductEvent.OnSaveClicked) },
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large
                ) {
                    Text(if (state.isSaving) "Сохранение..." else "Сохранить")
                }
            }
        }
    }
}

@Composable
private fun ProductPhotoPicker(
    imageUri: String,
    onPickClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Фото продукта",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (imageUri.isNotBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.extraLarge
            ) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = "Фото продукта",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onPickClick,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = null)
                Text(
                    text = if (imageUri.isBlank()) "Выбрать из галереи" else "Заменить фото",
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            if (imageUri.isNotBlank()) {
                OutlinedButton(
                    onClick = onRemoveClick,
                    shape = MaterialTheme.shapes.large
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                }
            }
        }
    }
}
