package com.hairdensity.tracker.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hairdensity.tracker.domain.model.GrowthDirection
import com.hairdensity.tracker.domain.model.GrowthLossResult
import com.hairdensity.tracker.presentation.theme.DensityHigh
import com.hairdensity.tracker.presentation.theme.DensityLow
import com.hairdensity.tracker.presentation.theme.DensityMedium

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GrowthLossCard(
    result: GrowthLossResult,
    modifier: Modifier = Modifier
) {
    val (icon, color, label) = when (result.direction) {
        GrowthDirection.GROWTH -> Triple(Icons.Default.TrendingUp, DensityHigh, "Growth Detected")
        GrowthDirection.LOSS -> Triple(Icons.Default.TrendingDown, DensityLow, "Loss Detected")
        GrowthDirection.STABLE -> Triple(Icons.Default.TrendingFlat, DensityMedium, "Stable")
        GrowthDirection.INSUFFICIENT_DATA -> Triple(Icons.Default.TrendingFlat, DensityMedium, "Need More Data")
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(label, style = MaterialTheme.typography.titleMedium, color = color)
                    if (result.direction != GrowthDirection.INSUFFICIENT_DATA) {
                        val prefix = if (result.densityChangePercent >= 0) "+" else ""
                        Text(
                            "$prefix${result.densityChangePercent}% avg change",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (result.direction != GrowthDirection.INSUFFICIENT_DATA) {
                Spacer(modifier = Modifier.height(12.dp))

                // Growth indicators
                val indicators = mutableListOf<Pair<String, Boolean>>()
                with(result.growthIndicators) {
                    if (babyHairs) indicators.add("Baby hairs" to true)
                    if (taperedEnds) indicators.add("Tapered ends" to true)
                    if (reducedScalpVisibility) indicators.add("Less scalp visible" to true)
                    if (darkSpots) indicators.add("New dark spots" to true)
                }
                with(result.lossIndicators) {
                    if (recedingHairline) indicators.add("Receding hairline" to false)
                    if (wideningPart) indicators.add("Widening part" to false)
                    if (increasedCrownVisibility) indicators.add("Crown thinning" to false)
                    if (patchyAreas) indicators.add("Patchy areas" to false)
                }

                if (indicators.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        indicators.forEach { (label, isGrowth) ->
                            AssistChip(
                                onClick = {},
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (isGrowth) DensityHigh.copy(alpha = 0.15f)
                                    else DensityLow.copy(alpha = 0.15f)
                                )
                            )
                        }
                    }
                }

                Text(
                    "Based on ${result.comparedSessionCount} previous sessions",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
