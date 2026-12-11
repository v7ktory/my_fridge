package com.example.testing.shopping

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.testing.presentation.screens.shopping_list.ShoppingListContent
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShoppingListUiTest {
    @get:Rule
    val compose = createComposeRule()
    private lateinit var fixture: ShoppingTestFixture

    @Before
    fun setup() {
        fixture = ShoppingTestFixture()
        compose.setContent {
            val state by fixture.viewModel.uiState.collectAsState()
            MaterialTheme {
                ShoppingListContent(state, fixture.viewModel::onEvent)
            }
        }
        compose.waitUntil(5_000) { !fixture.viewModel.uiState.value.isLoading }
    }

    @After
    fun cleanup() = fixture.close()

    @Test
    fun emptyNameShowsValidationErrorAndKeepsEmptyList() {
        compose.onNodeWithText("Добавить").performClick()
        compose.onNodeWithText("Введите название покупки").assertIsDisplayed()
        compose.onNodeWithText("Список покупок пуст").assertIsDisplayed()
    }

    @Test
    fun enteringPurchaseAndAddingItDisplaysNewRowAndClearsForm() {
        compose.onNodeWithText("Что купить").performTextInput("Молоко")
        compose.onNodeWithText("Кол-во").performTextInput("2")
        compose.onNodeWithText("Добавить").performClick()
        compose.waitUntil(5_000) {
            fixture.viewModel.uiState.value.let { it.items.size == 1 && it.newName.isEmpty() }
        }
        compose.onNodeWithText("Молоко").assertIsDisplayed()
        compose.onNodeWithText("2 шт").assertIsDisplayed()
        compose.onNodeWithText("Список покупок пуст").assertDoesNotExist()
        compose.onNodeWithText("Что купить").assertIsDisplayed()
    }
}
