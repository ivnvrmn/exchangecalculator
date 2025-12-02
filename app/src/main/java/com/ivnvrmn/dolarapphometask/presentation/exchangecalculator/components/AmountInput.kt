package com.ivnvrmn.dolarapphometask.presentation.exchangecalculator.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ivnvrmn.dolarapphometask.ui.theme.GreenBrand

@Composable
fun AmountInput(
    amount: String,
    onAmountChange: (String) -> Unit,
    focused: Boolean,
    onFocused: () -> Unit,
    isUpdating: Boolean = false,
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val interaction = remember { MutableInteractionSource() }

    LaunchedEffect(focused) {
        if (focused) {
            focusRequester.requestFocus()
        }
    }

    LaunchedEffect(interaction) {
        interaction.interactions.collect { event ->
            if (event is PressInteraction.Release) {
                onFocused()
            }
        }
    }

    // Filter: only digits + one dot, no leading multiple zeros like "00"
    fun sanitize(input: String): String {
        var text = input.replace(",", ".") // allow comma, normalize to dot
        // keep only digits and dots
        text = text.filter { it.isDigit() || it == '.' }

        // only one dot
        val firstDotIndex = text.indexOf('.')
        if (firstDotIndex != -1) {
            val before = text.substring(0, firstDotIndex + 1)
            val after = text.substring(firstDotIndex + 1).replace(".", "")
            text = before + after
        }

        return text
    }

    if (isUpdating) {
        ShimmerIndicator(heightDp = 28.dp, widthDp = 48.dp)
    } else {
        Row {
            BasicTextField(
                value = amount,
                onValueChange = { raw ->
                    val cleaned = sanitize(raw)
                    onAmountChange(cleaned)
                },
                modifier = Modifier
                    .focusRequester(focusRequester)
                    .focusable(interactionSource = interaction),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    textAlign = TextAlign.End,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                ),
                singleLine = true,
                cursorBrush = SolidColor(GreenBrand),
            )
            if (amount.isEmpty()) {
                Text(
                    text = "0",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                )
            }
        }
    }
}