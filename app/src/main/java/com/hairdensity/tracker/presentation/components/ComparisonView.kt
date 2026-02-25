package com.hairdensity.tracker.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.hairdensity.tracker.presentation.theme.DensityHigh
import com.hairdensity.tracker.presentation.theme.DensityLow
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ComparisonView(
    beforePhotoPath: String,
    beforeDensity: Double,
    beforeTimestamp: Instant,
    afterPhotoPath: String,
    afterDensity: Double,
    afterTimestamp: Instant,
    modifier: Modifier = Modifier
) {
    val dateFormatter = DateTimeFormatter.ofPattern("MMM dd")
        .withZone(ZoneId.systemDefault())

    val change = afterDensity - beforeDensity
    val changeText = if (change >= 0) "+${String.format("%.1f", change)}%" else "${String.format("%.1f", change)}%"
    val changeColor = if (change >= 0) DensityHigh else DensityLow

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Before
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Before",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                AsyncImage(
                    model = File(beforePhotoPath),
                    contentDescription = "Before photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp))
                )
                Text(
                    text = "${beforeDensity.toInt()}%",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = dateFormatter.format(beforeTimestamp),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // After
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "After",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                AsyncImage(
                    model = File(afterPhotoPath),
                    contentDescription = "After photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp))
                )
                Text(
                    text = "${afterDensity.toInt()}%",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = dateFormatter.format(afterTimestamp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Change indicator
        Text(
            text = "Change: $changeText",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = changeColor,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
