package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Source
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BcsSubjects
import com.example.data.ErrorLogEntry
import com.example.data.ErrorReasonCode
import com.example.data.RetrievalMcq
import com.example.data.StudyNote
import com.example.ui.components.ArrowMapSection
import com.example.ui.components.ProvenancePill
import com.example.ui.components.StudyBlockCard
import com.example.ui.theme.LocalStudyBlockPalette
import kotlinx.coroutines.delay

@Composable
fun TopicCardSection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    val subject = BcsSubjects.byId(note.subjectId)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "TOPIC CARD",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            MetaLine("Subject", "${subject.nameEn} (${subject.nameBn}) · ${subject.marks50thBcs} marks")
            if (note.sharePercent.isNotBlank() || note.expectedMarks.isNotBlank()) {
                MetaLine("Weight & Yield", "${note.sharePercent}  ·  ${note.expectedMarks}")
            }
            if (note.examsSeen.isNotEmpty()) {
                MetaLine("Exams Seen", note.examsSeen.joinToString(" · "))
            }
            if (note.buildsOn.isNotBlank()) {
                MetaLine("Builds On", note.buildsOn)
            }
            if (note.connectsTo.isNotBlank()) {
                MetaLine("Connects To", note.connectsTo)
            }
            MetaLine("Study Time & Freshness", "${note.studyTimeMinutes} min  ·  Data as of ${note.dataAsOf}")
        }
    }
}

@Composable
private fun MetaLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun PreTestSection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    val revealed = remember(note.id) { mutableStateMapOf<Int, Boolean>() }

    StudyBlockCard(
        title = "Pre-Test (Check Before Reading)",
        backgroundColor = palette.retrievalBg,
        accentBarColor = palette.retrievalBar,
        icon = Icons.Outlined.Psychology
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            note.preTestItems.forEachIndexed { idx, item ->
                val isOpen = revealed[idx] == true
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { revealed[idx] = !isOpen }
                        .testTag("pretest_item_$idx")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${idx + 1}. ${item.question}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (isOpen) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = "Reveal pre-test answer"
                            )
                        }
                        AnimatedVisibility(visible = isOpen) {
                            Column {
                                Spacer(modifier = Modifier.height(6.dp))
                                HorizontalDivider(color = palette.hairline)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.answerHint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.retrievalBar
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HookAndStorySection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    val flippedTerms = remember(note.id) { mutableStateMapOf<Int, Boolean>() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (note.hookQuestion.isNotBlank()) {
            StudyBlockCard(
                title = "Hook",
                backgroundColor = palette.storyBg,
                accentBarColor = palette.storyBar,
                icon = Icons.Outlined.Lightbulb
            ) {
                Text(
                    text = note.hookQuestion,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (note.storyBody.isNotBlank()) {
            StudyBlockCard(
                title = "Story",
                backgroundColor = palette.storyBg,
                accentBarColor = palette.storyBar,
                icon = Icons.Outlined.AutoStories
            ) {
                if (note.storyTitle.isNotBlank()) {
                    Text(
                        text = note.storyTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Text(
                    text = note.storyBody,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (note.storyReconstructionNote.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = note.storyReconstructionNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (note.storyTerms.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "STORY TERMS (TAP TO FLIP)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.storyBar
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        note.storyTerms.forEachIndexed { idx, st ->
                            val flipped = flippedTerms[idx] == true
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, palette.hairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { flippedTerms[idx] = !flipped }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = st.term,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (st.cue.isNotBlank()) {
                                            Text(
                                                text = st.cue,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.storyBar
                                            )
                                        }
                                    }
                                    if (flipped) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = st.meaning,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    } else {
                                        Text(
                                            text = "অর্থ ও ব্যাখ্যা দেখতে ট্যাপ করো",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BigPictureMapSection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    StudyBlockCard(
        title = "Big Picture Map",
        backgroundColor = palette.neuralWebBg,
        accentBarColor = palette.neuralWebBar,
        icon = Icons.Outlined.Route
    ) {
        ArrowMapSection(nodes = note.mapNodes)
    }
}

@Composable
fun KeyTermsSection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    StudyBlockCard(
        title = "Key Terms",
        backgroundColor = MaterialTheme.colorScheme.surface,
        accentBarColor = MaterialTheme.colorScheme.primary
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            note.keyTerms.forEach { kt ->
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = kt.term,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1f)
                        )
                        if (kt.provenance.isNotBlank()) {
                            ProvenancePill(kt.provenance)
                        }
                    }
                    Text(
                        text = kt.definition,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(color = palette.hairline, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
    }
}

@Composable
fun CoreConceptsSection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    val expandedCards = remember(note.id) { mutableStateMapOf<Int, Boolean>() }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "CORE CONCEPTS (FACT CARDS)",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        note.factCards.forEachIndexed { idx, card ->
            val isExpanded = expandedCards[idx] ?: (idx == 0)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, palette.hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedCards[idx] = !isExpanded }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "FACT #${idx + 1}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            ProvenancePill(card.provenance)
                            if (card.verifyBeforeExam) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = palette.confusionBg
                                ) {
                                    Text(
                                        text = "পরীক্ষার আগে যাচাই করো",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.confusionBar,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = "Toggle neural routes"
                        )
                    }

                    Text(
                        text = card.fact,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (card.whyItMatters.isNotBlank()) {
                        Text(
                            text = "কেন গুরুত্বপূর্ণ: ${card.whyItMatters}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(visible = isExpanded && card.neuralRoutes.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.neuralWebBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "NEURAL ROUTES",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = palette.neuralWebBar
                                )
                                card.neuralRoutes.forEach { route ->
                                    Text(
                                        text = "• $route",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CauseEffectSection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    StudyBlockCard(
        title = "Cause → Effect",
        backgroundColor = palette.causeEffectBg,
        accentBarColor = palette.causeEffectBar,
        icon = Icons.Outlined.Route
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            note.causeEffectChains.forEach { chain ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = palette.causeEffectBar
                            ) {
                                Text(
                                    text = chain.level,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = chain.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        chain.steps.forEachIndexed { idx, step ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = if (idx == 0) "①" else "⇒",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.causeEffectBar
                                )
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (chain.takeaway.isNotBlank()) {
                            HorizontalDivider(color = palette.hairline)
                            Text(
                                text = "সারসংক্ষেপ: ${chain.takeaway}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.causeEffectBar
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NeuralWebSection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    StudyBlockCard(
        title = "Neural Web & Bridges",
        backgroundColor = palette.neuralWebBg,
        accentBarColor = palette.neuralWebBar,
        icon = Icons.Outlined.Hub
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            note.neuralWebHubs.forEach { hub ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = hub.hub,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.neuralWebBar
                        )
                        hub.links.forEach { link ->
                            Text(
                                text = "• $link",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            if (note.bridgeList.isNotEmpty()) {
                Text(
                    text = "CROSS-TOPIC BRIDGES",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.neuralWebBar
                )
                note.bridgeList.forEach { bridge ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, palette.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = bridge.relation,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = bridge.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MnemonicsSection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    val expanded = remember(note.id) { mutableStateMapOf<Int, Boolean>() }

    StudyBlockCard(
        title = "Mnemonics",
        backgroundColor = palette.mnemonicBg,
        accentBarColor = palette.mnemonicBar,
        icon = Icons.Outlined.TipsAndUpdates
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            note.mnemonics.forEachIndexed { idx, mn ->
                val showDecode = expanded[idx] ?: true
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, palette.mnemonicBar.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded[idx] = !showDecode }
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = mn.toolType.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.mnemonicBar
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = palette.mnemonicBg
                            ) {
                                Text(
                                    text = "Bellezza ${mn.score}/12",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = palette.mnemonicBar,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = mn.device,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = mn.encodes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        AnimatedVisibility(visible = showDecode && mn.decodeLines.isNotEmpty()) {
                            Column(
                                modifier = Modifier.padding(top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                HorizontalDivider(color = palette.hairline)
                                Spacer(modifier = Modifier.height(4.dp))
                                mn.decodeLines.forEach { line ->
                                    Text(
                                        text = "▸ $line",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConfusionBreakerSection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    StudyBlockCard(
        title = "Confusion Breaker",
        backgroundColor = palette.confusionBg,
        accentBarColor = palette.confusionBar,
        icon = Icons.Outlined.CompareArrows
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            note.confusionBreakers.forEach { cb ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = cb.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.confusionBar
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Header row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.confusionBg, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "বিষয়",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(0.8f)
                            )
                            Text(
                                text = cb.leftHeader,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1.1f)
                            )
                            Text(
                                text = cb.rightHeader,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1.1f)
                            )
                        }
                        cb.rows.forEach { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = row.aspect,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    modifier = Modifier.weight(0.8f)
                                )
                                Text(
                                    text = row.leftValue,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1.1f)
                                )
                                Text(
                                    text = row.rightValue,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1.1f)
                                )
                            }
                            HorizontalDivider(color = palette.hairline)
                        }
                        if (cb.memoryHook.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "মনে রাখার সূত্র: ${cb.memoryHook}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.confusionBar
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExamRadarSection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    var selectedFamily by remember(note.id) { mutableStateOf("All") }
    val families = remember(note.examRadarItems) {
        listOf("All") + note.examRadarItems.map { it.examFamily }.distinct()
    }
    val visibleItems = remember(note.examRadarItems, selectedFamily) {
        note.examRadarItems.filter { selectedFamily == "All" || it.examFamily == selectedFamily }
    }

    StudyBlockCard(
        title = "Exam Radar (4-Point Analysis)",
        backgroundColor = palette.examRadarBg,
        accentBarColor = palette.examRadarBar,
        icon = Icons.Outlined.Radar
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Static section-local filter inside Exam Radar (NOT in sticky bar!)
            if (families.size > 2) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(families) { fam ->
                        FilterChip(
                            selected = fam == selectedFamily,
                            onClick = { selectedFamily = fam },
                            label = { Text(fam) }
                        )
                    }
                }
            }

            visibleItems.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = palette.examRadarBar
                            ) {
                                Text(
                                    text = item.smartTag.ifBlank { "[${item.examFamily}]" },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = item.question,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "১. সঠিক উত্তর: ${item.correctAnswer}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.retrievalBar
                        )
                        if (item.whyCorrect.isNotBlank()) {
                            Text(
                                text = "২. কেন সঠিক: ${item.whyCorrect}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (item.distractorTrap.isNotBlank()) {
                            Text(
                                text = "৩. অপশন ফাঁদ: ${item.distractorTrap}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.confusionBar
                            )
                        }
                        if (item.nextVariant.isNotBlank()) {
                            Text(
                                text = "৪. পরবর্তী সম্ভাব্য প্রশ্ন: ${item.nextVariant}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.examRadarBar
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CadreInsightSection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    StudyBlockCard(
        title = "Cadre Insight",
        backgroundColor = MaterialTheme.colorScheme.surface,
        accentBarColor = MaterialTheme.colorScheme.primary,
        icon = Icons.Outlined.AccountBalance
    ) {
        Text(
            text = note.cadreInsight,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun RetrievalCheckSection(
    note: StudyNote,
    onAddErrorLog: (ErrorLogEntry) -> Unit
) {
    val palette = LocalStudyBlockPalette.current
    var timerSeconds by remember(note.id) { mutableIntStateOf(120) }
    var timerRunning by remember(note.id) { mutableStateOf(false) }

    val selectedOptions = remember(note.id) { mutableStateMapOf<Int, Int>() }
    val revealedQa = remember(note.id) { mutableStateMapOf<String, Boolean>() }
    var mcqForErrorDialog by remember { mutableStateOf<RetrievalMcq?>(null) }

    LaunchedEffect(timerRunning) {
        while (timerRunning && timerSeconds > 0) {
            delay(1_000L)
            timerSeconds--
        }
        if (timerSeconds == 0) timerRunning = false
    }

    if (mcqForErrorDialog != null) {
        val targetMcq = mcqForErrorDialog!!
        var pickedReason by remember { mutableStateOf(ErrorReasonCode.C) }
        AlertDialog(
            onDismissRequest = { mcqForErrorDialog = null },
            title = { Text("Add to Error Log (N/C/F/R)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = targetMcq.question,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = "Why was this missed?",
                        style = MaterialTheme.typography.labelMedium
                    )
                    ErrorReasonCode.entries.forEach { reason ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (pickedReason == reason) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { pickedReason = reason }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${reason.code} — ${reason.title}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = reason.fixHint,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val correctText = targetMcq.options.getOrNull(targetMcq.correctIndex).orEmpty()
                        onAddErrorLog(
                            ErrorLogEntry(
                                noteId = note.id,
                                subjectId = note.subjectId,
                                topicTitle = note.topicTitle,
                                question = targetMcq.question,
                                correctAnswer = correctText,
                                explanation = targetMcq.explanation,
                                reasonCode = pickedReason.code,
                                consecutiveCorrect = 0
                            )
                        )
                        mcqForErrorDialog = null
                    }
                ) {
                    Text("Save Error")
                }
            },
            dismissButton = {
                TextButton(onClick = { mcqForErrorDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    StudyBlockCard(
        title = "Retrieval Check (Active Recall)",
        backgroundColor = palette.retrievalBg,
        accentBarColor = palette.retrievalBar,
        icon = Icons.Outlined.Quiz
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // A. 2-Minute Brain Dump Timer
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, palette.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "A. 2-MINUTE BRAIN DUMP",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.retrievalBar
                        )
                        val mins = timerSeconds / 60
                        val secs = timerSeconds % 60
                        Text(
                            text = "%d:%02d — নোট না দেখে মূল পয়েন্টগুলো মনে করো".format(mins, secs),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { timerRunning = !timerRunning },
                            modifier = Modifier.testTag("brain_dump_timer_button")
                        ) {
                            Icon(
                                imageVector = if (timerRunning) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                                contentDescription = if (timerRunning) "Pause timer" else "Start timer",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (timerRunning) "Pause" else "Start")
                        }
                        if (timerSeconds != 120) {
                            TextButton(
                                onClick = {
                                    timerRunning = false
                                    timerSeconds = 120
                                }
                            ) {
                                Icon(Icons.Outlined.Refresh, contentDescription = "Reset timer")
                            }
                        }
                    }
                }
            }

            // Why & Cued Recall Questions
            if (note.retrievalWhyQuestions.isNotEmpty()) {
                Text(
                    text = "B. WHY QUESTIONS (TAP TO REVEAL)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.retrievalBar
                )
                note.retrievalWhyQuestions.forEachIndexed { idx, qa ->
                    QaRevealCard(
                        keyId = "why_$idx",
                        prompt = qa.prompt,
                        answer = qa.answer,
                        revealed = revealedQa["why_$idx"] == true,
                        onToggle = { revealedQa["why_$idx"] = !(revealedQa["why_$idx"] ?: false) }
                    )
                }
            }

            if (note.retrievalCuedItems.isNotEmpty()) {
                Text(
                    text = "C. CUED RECALL",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.retrievalBar
                )
                note.retrievalCuedItems.forEachIndexed { idx, qa ->
                    QaRevealCard(
                        keyId = "cued_$idx",
                        prompt = qa.prompt,
                        answer = qa.answer,
                        revealed = revealedQa["cued_$idx"] == true,
                        onToggle = { revealedQa["cued_$idx"] = !(revealedQa["cued_$idx"] ?: false) }
                    )
                }
            }

            // Interactive Graded MCQs
            if (note.retrievalMcqs.isNotEmpty()) {
                val answeredCount = selectedOptions.size
                val correctCount = selectedOptions.entries.count { (idx, chosen) ->
                    note.retrievalMcqs.getOrNull(idx)?.correctIndex == chosen
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "D. EXAM PRACTICE MCQ",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.retrievalBar
                    )
                    if (answeredCount > 0) {
                        Text(
                            text = "Score: $correctCount / ${note.retrievalMcqs.size}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.retrievalBar
                        )
                    }
                }

                note.retrievalMcqs.forEachIndexed { qIdx, mcq ->
                    val chosen = selectedOptions[qIdx]
                    val answered = chosen != null
                    val isRight = answered && chosen == mcq.correctIndex

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, palette.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Q${qIdx + 1}. ${mcq.question}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.weight(1f)
                                )
                                if (mcq.smartTag.isNotBlank()) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = mcq.smartTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.examRadarBar
                                    )
                                }
                            }

                            mcq.options.forEachIndexed { optIdx, optText ->
                                val bg = when {
                                    !answered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    optIdx == mcq.correctIndex -> palette.retrievalBg
                                    optIdx == chosen -> palette.confusionBg
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                }
                                val border = when {
                                    !answered -> palette.hairline
                                    optIdx == mcq.correctIndex -> palette.retrievalBar
                                    optIdx == chosen -> palette.confusionBar
                                    else -> palette.hairline
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = bg,
                                    border = BorderStroke(1.dp, border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedOptions[qIdx] = optIdx }
                                        .testTag("mcq_${qIdx}_opt_$optIdx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .background(
                                                    MaterialTheme.colorScheme.surface,
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = listOf("ক", "খ", "গ", "ঘ").getOrElse(optIdx) { "${optIdx + 1}" },
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                        Text(
                                            text = optText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            if (answered) {
                                Text(
                                    text = if (isRight) "সঠিক! ${mcq.explanation}" else "ভুল হয়েছে। ${mcq.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isRight) palette.retrievalBar else palette.confusionBar
                                )
                                if (!isRight) {
                                    OutlinedButton(
                                        onClick = { mcqForErrorDialog = mcq },
                                        modifier = Modifier.testTag("add_error_log_btn_$qIdx")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.WarningAmber,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Add to Error Log (N/C/F/R)")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Reverse Recall
            if (note.retrievalReverseQuestions.isNotEmpty()) {
                Text(
                    text = "E. REVERSE RECALL",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.retrievalBar
                )
                note.retrievalReverseQuestions.forEachIndexed { idx, qa ->
                    QaRevealCard(
                        keyId = "rev_$idx",
                        prompt = qa.prompt,
                        answer = qa.answer,
                        revealed = revealedQa["rev_$idx"] == true,
                        onToggle = { revealedQa["rev_$idx"] = !(revealedQa["rev_$idx"] ?: false) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QaRevealCard(
    keyId: String,
    prompt: String,
    answer: String,
    revealed: Boolean,
    onToggle: () -> Unit
) {
    val palette = LocalStudyBlockPalette.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("qa_card_$keyId")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = prompt,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (revealed) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = "Reveal answer"
                )
            }
            AnimatedVisibility(visible = revealed) {
                Text(
                    text = answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.retrievalBar,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
fun QuickRevisionSection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    val borderColor = palette.quickRevisionBorder

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.quickRevisionBg, RoundedCornerShape(16.dp))
            .drawBehind {
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                    )
                )
            }
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "QUICK REVISION SHEET (1-SCREEN EXAM SUMMARY)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = borderColor
            )
            note.quickRevisionLines.forEachIndexed { idx, line ->
                Text(
                    text = "${idx + 1}. $line",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (note.topTraps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.confusionBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "TOP EXAM TRAPS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.confusionBar
                        )
                        note.topTraps.forEach { trap ->
                            Text(
                                text = "⚠ $trap",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SourcesSection(note: StudyNote) {
    val palette = LocalStudyBlockPalette.current
    StudyBlockCard(
        title = "Sources & Verification",
        backgroundColor = MaterialTheme.colorScheme.surface,
        accentBarColor = palette.classNoteBar,
        icon = Icons.Outlined.Source
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            note.sources.forEach { src ->
                Text(
                    text = "• $src",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Data verified as of ${note.dataAsOf}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
