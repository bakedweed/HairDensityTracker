package com.hairdensity.tracker.presentation.screen.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.hairdensity.tracker.domain.model.GrowthDirection
import com.hairdensity.tracker.domain.model.TrendDirection
import com.hairdensity.tracker.presentation.components.DensityGaugeCard
import com.hairdensity.tracker.presentation.components.DensityTrendChart
import com.hairdensity.tracker.presentation.components.GrowthLossCard
import com.hairdensity.tracker.presentation.components.LoadingIndicator
import com.hairdensity.tracker.presentation.components.ProfileChip
import com.hairdensity.tracker.presentation.components.TreatmentDaysCounter
import com.hairdensity.tracker.presentation.theme.DensityHigh
import com.hairdensity.tracker.presentation.theme.DensityLow
import com.hairdensity.tracker.presentation.theme.DensityMedium
import java.io.File
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onTakePhoto: () -> Unit,
    onViewHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProfileSelector: () -> Unit,
    onOpenTips: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Hair Density Tracker")
                        uiState.profile?.let { profile ->
                            ProfileChip(
                                profileName = profile.name,
                                onClick = onOpenProfileSelector
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onOpenTips) {
                        Icon(Icons.Default.Lightbulb, contentDescription = "Tips")
                    }
                    IconButton(onClick = onViewHistory) {
                        Icon(Icons.Default.History, contentDescription = "History")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onTakePhoto,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = "Take Photo",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator(message = "Loading dashboard...")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Treatment days counter
                uiState.profile?.let { profile ->
                    TreatmentDaysCounter(treatmentStartDate = profile.treatmentStartDate)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (uiState.latestMeasurement != null) {
                    val measurement = uiState.latestMeasurement!!

                    // Density gauge
                    DensityGaugeCard(
                        densityPercentage = measurement.densityPercentage,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Growth/Loss card
                    uiState.growthLoss?.let { growthLoss ->
                        if (growthLoss.direction != GrowthDirection.INSUFFICIENT_DATA) {
                            GrowthLossCard(result = growthLoss)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    // Trend indicator
                    uiState.trend?.let { trend ->
                        if (trend.dataPoints.size >= 2) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = when (trend.direction) {
                                                TrendDirection.IMPROVING -> Icons.Default.TrendingUp
                                                TrendDirection.DECLINING -> Icons.Default.TrendingDown
                                                TrendDirection.STABLE -> Icons.Default.TrendingFlat
                                            },
                                            contentDescription = null,
                                            tint = when (trend.direction) {
                                                TrendDirection.IMPROVING -> DensityHigh
                                                TrendDirection.DECLINING -> DensityLow
                                                TrendDirection.STABLE -> DensityMedium
                                            }
                                        )
                                        Text(
                                            text = when (trend.direction) {
                                                TrendDirection.IMPROVING -> "Improving"
                                                TrendDirection.DECLINING -> "Declining"
                                                TrendDirection.STABLE -> "Stable"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(start = 8.dp)
                                        )
                                    }
                                    val changePrefix = if (trend.percentageChange >= 0) "+" else ""
                                    Text(
                                        text = "$changePrefix${trend.percentageChange}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = when (trend.direction) {
                                            TrendDirection.IMPROVING -> DensityHigh
                                            TrendDirection.DECLINING -> DensityLow
                                            TrendDirection.STABLE -> DensityMedium
                                        }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    // Latest photo
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Latest Photo", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            AsyncImage(
                                model = File(measurement.photoPath),
                                contentDescription = "Latest hair photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a")
                                .withZone(ZoneId.systemDefault())
                            Text(
                                text = "Taken: ${dateFormatter.format(measurement.timestamp)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Trend chart
                    uiState.trend?.let { trend ->
                        DensityTrendChart(
                            dataPoints = trend.dataPoints,
                            title = "Density Trend (${trend.periodDays} days)"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Total measurements: ${uiState.totalMeasurements}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    TextButton(
                        onClick = onOpenTips,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                        Text("Tracking Tips")
                    }

                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("No measurements yet", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "Tap the camera button to take your first photo",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
