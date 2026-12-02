package com.official.tinytrio.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun Stat(label: String, value: String, modifier: Modifier = Modifier, highlight: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) colors.primaryContainer else colors.surfaceContainerLow,
            contentColor = if (highlight) colors.onPrimaryContainer else colors.onSurface,
        ),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium,
                color = if (highlight) colors.onPrimaryContainer.copy(alpha = .8f) else colors.onSurfaceVariant,
            )
            Text(value, style = MaterialTheme.typography.titleLarge, maxLines = 1)
        }
    }
}

