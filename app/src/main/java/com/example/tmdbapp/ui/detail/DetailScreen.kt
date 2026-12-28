package com.example.tmdbapp.ui.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tmdbapp.ui.common.BackRow
import com.example.tmdbapp.ui.common.UiState

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MovieDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        BackRow(onBack = onBack)

        when (val state = uiState) {
            is UiState.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            is UiState.Error -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column {
                    Text(
                        text = "Error: ${state.message ?: state.type}",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Button(onClick = viewModel::retry) { Text("Retry") }
                }
            }

            is UiState.Success -> Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = state.data.title,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.testTag("detail_title"),
                )
                Text(
                    text = state.data.overview,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}
