package com.example.tmdbapp.ui.common

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

@Composable
fun BackRow(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = onBack,
        modifier = modifier.testTag("back_button"),
    ) {
        Text("< Back")
    }
}
