package com.hairdensity.tracker.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hairdensity.tracker.presentation.theme.DensityHigh
import com.hairdensity.tracker.presentation.theme.DensityLow
import com.hairdensity.tracker.presentation.theme.DensityMedium

@Composable
fun SkinConditionCard(
    conditionScore: Double,
    evenness: Double?,
    modifier: Modifier = Modifier
) {
    val color = when {
        conditionScore >= 70 -> DensityHigh
        conditionScore >= 40 -> DensityMedium
        else -> DensityLow
    }

    val label = when {
        conditionScore >= 70 -> "Good"
        conditionScore >= 40 -> "Fair"
        else -> "Needs Attention"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Skin Condition", style = MaterialTheme.typography.titleMedium)

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${conditionScore.toInt()}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = color
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(label, style = MaterialTheme.typography.bodyLarge, color = color)
                    Text("out of 100", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { (conditionScore / 100.0).toFloat() },
                modifier = Modifier.fillMaxWidth(),
                color = color
            )

            if (evenness != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Evenness: ${evenness.toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
