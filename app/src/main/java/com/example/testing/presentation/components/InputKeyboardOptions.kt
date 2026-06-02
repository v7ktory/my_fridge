package com.example.testing.presentation.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.intl.LocaleList

private val RuEnInputLocales = LocaleList("ru-RU,en-US")

fun multilingualTextKeyboardOptions(
    imeAction: ImeAction = ImeAction.Default,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences
): KeyboardOptions = KeyboardOptions(
    capitalization = capitalization,
    keyboardType = KeyboardType.Text,
    imeAction = imeAction,
    hintLocales = RuEnInputLocales
)
