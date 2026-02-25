package com.hairdensity.tracker.presentation.screen.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hairdensity.tracker.presentation.components.ComparisonView
import com.hairdensity.tracker.presentation.components.LoadingIndicator
import com.hairdensity.tracker.presentation.components.PhotoThumbnailCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onCompare: (Long, Long) -> Unit = { _, _ -> },
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (uiState.isCompareMode) "Select 2 to Compare"
                        else "Measurement History"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::toggleCompareMode) {
                        Icon(
                            Icons.Default.Compare,
                            contentDescription = "Compare",
                            tint = if (uiState.isCompareMode)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator(message = "Loading history...")
            }
        } else if (uiState.measurements.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No measurements yet",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Take your first photo from the dashboard",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(
                    items = uiState.measurements,
                    key = { it.id }
                ) { measurement ->
                    PhotoThumbnailCard(
                        photoPath = measurement.photoPath,
                        densityPercentage = measurement.densityPercentage,
                        timestamp = measurement.timestamp,
                        isSelected = uiState.selectedIds.contains(measurement.id),
                        onClick = {
                            if (uiState.isCompareMode) {
                                viewModel.toggleSelection(measurement.id)
                            }
                        }
                    )
                }
            }
        }

        // Comparison dialog
        if (uiState.showComparisonDialog && uiState.comparisonResult != null) {
            val result = uiState.comparisonResult!!
            AlertDialog(
                onDismissRequest = viewModel::dismissComparison,
                title = { Text("Comparison (${result.daysBetween} days apart)") },
                text = {
                    ComparisonView(
                        beforePhotoPath = result.before.photoPath,
                        beforeDensity = result.before.densityPercentage,
                        beforeTimestamp = result.before.timestamp,
                        afterPhotoPath = result.after.photoPath,
                        afterDensity = result.after.densityPercentage,
                        afterTimestamp = result.after.timestamp
                    )
                },
                confirmButton = {
                    TextButton(onClick = viewModel::dismissComparison) {
                        Text("Close")
                    }
                }
            )
        }
    }
}
