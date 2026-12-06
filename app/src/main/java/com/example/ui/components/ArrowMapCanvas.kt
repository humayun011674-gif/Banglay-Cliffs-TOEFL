package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MapNode
import com.example.ui.theme.LocalStudyBlockPalette

/**
 * Renders the Neural Web Big Picture Arrow Map (→, ⇒, ⇢, ↔, ↻) with an interactive
 * Blank Twin toggle that masks node details to first-letter recall cues.
 */
@Composable
fun ArrowMapSection(
    nodes: List<MapNode>,
    modifier: Modifier = Modifier
) {
    val palette = LocalStudyBlockPalette.current
    var blankTwinEnabled by remember { mutableStateOf(false) }
    val revealedIndices = remember { mutableStateMapOf<Int, Boolean>() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "→ Sequence  ⇒ Cause  ⇢ Branch  ↔ Contrast  ↻ Cycle",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = blankTwinEnabled,
                onClick = {
                    blankTwinEnabled = !blankTwinEnabled
                    revealedIndices.clear()
                },
                label = {
                    Text(
                        text = if (blankTwinEnabled) "Blank Twin ON" else "Blank Twin",
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = if (blankTwinEnabled) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = "Toggle Blank Twin recall mode",
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier.testTag("blank_twin_toggle")
            )
        }

        nodes.forEachIndexed { index, node ->
            val isMasked = blankTwinEnabled && revealedIndices[index] != true
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isMasked) MaterialTheme.colorScheme.tertiary else palette.hairline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = blankTwinEnabled) {
                        revealedIndices[index] = !(revealedIndices[index] ?: false)
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isMasked) maskToFirstCue(node.title) else node.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (node.detail.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (isMasked) "ট্যাপ করে মনে করার চেষ্টা করো এবং উত্তর দেখো..." else node.detail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isMasked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (index < nodes.lastIndex) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = node.arrowToNext.ifBlank { "⇒" },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = arrowMeaningLabel(node.arrowToNext),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun maskToFirstCue(text: String): String {
    val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return "_____"
    return words.take(3).joinToString(" ") { w ->
        val prefix = w.take(2)
        "$prefix••••"
    }
}

private fun arrowMeaningLabel(arrow: String): String = when (arrow.trim()) {
    "→" -> "Next step"
    "⇒" -> "Causes / leads to"
    "⇢" -> "Branch / extension"
    "↔" -> "Contrast / link"
    "↻" -> "Feedback / cycle"
    else -> "Leads to"
}
