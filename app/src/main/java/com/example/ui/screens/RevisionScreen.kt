package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BcsSubjects
import com.example.data.ErrorLogEntry
import com.example.data.ErrorReasonCode
import com.example.data.MnemonicRegisterEntry
import com.example.data.SpacedRevisionCalculator
import com.example.data.StudyNote
import com.example.data.UserProfile
import com.example.ui.components.AuthorFooterCard
import com.example.ui.theme.LocalStudyBlockPalette
import com.example.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevisionScreen(
    notesState: UiState<List<StudyNote>>,
    errorLogsState: UiState<List<ErrorLogEntry>>,
    mnemonicsState: UiState<List<MnemonicRegisterEntry>>,
    profile: UserProfile?,
    customPhotoPath: String?,
    photoVersion: Long,
    onOpenNote: (StudyNote) -> Unit,
    onCompleteReview: (StudyNote) -> Unit,
    onMasteryStep: (ErrorLogEntry) -> Unit,
    onDeleteErrorLog: (String) -> Unit,
    onDeleteMnemonic: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalStudyBlockPalette.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedReasonFilter by remember { mutableStateOf<String?>(null) }
    var mnemonicSearch by remember { mutableStateOf("") }

    val notes = (notesState as? UiState.Success)?.data.orEmpty()
    val errorLogs = (errorLogsState as? UiState.Success)?.data.orEmpty()
    val mnemonics = (mnemonicsState as? UiState.Success)?.data.orEmpty()

    val sortedByDue = remember(notes) {
        notes.sortedBy { it.nextReviewEpochMs }
    }
    val filteredErrors = remember(errorLogs, selectedReasonFilter) {
        errorLogs.filter { selectedReasonFilter == null || it.reasonCode == selectedReasonFilter }
    }
    val filteredMnemonics = remember(mnemonics, mnemonicSearch) {
        val q = mnemonicSearch.trim()
        mnemonics.filter {
            q.isEmpty() ||
                it.device.contains(q, ignoreCase = true) ||
                it.encodes.contains(q, ignoreCase = true) ||
                it.topicTitle.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("revision_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = "SPACED REVISION · ERROR LOG · REGISTER",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "Revision & Memory Hub",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Schedule (${profile?.daysLeft ?: 90}d left): ${SpacedRevisionCalculator.scheduleSummaryText(profile?.daysLeft ?: 90)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Due (${notes.count { SpacedRevisionCalculator.isDueNow(it.nextReviewEpochMs) }})") },
                modifier = Modifier.testTag("revision_tab_due")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Error Log (${errorLogs.size})") },
                modifier = Modifier.testTag("revision_tab_errors")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Mnemonics (${mnemonics.size})") },
                modifier = Modifier.testTag("revision_tab_mnemonics")
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    if (sortedByDue.isEmpty()) {
                        item(key = "no_due_notes") {
                            EmptyRevisionCard("No chapters in your spaced revision queue yet.")
                        }
                    } else {
                        items(sortedByDue, key = { it.id }) { note ->
                            val isDue = SpacedRevisionCalculator.isDueNow(note.nextReviewEpochMs)
                            val subject = BcsSubjects.byId(note.subjectId)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isDue) palette.storyBar else palette.hairline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenNote(note) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${subject.shortLabel} · Reviewed ${note.reviewCount}×",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = SpacedRevisionCalculator.formatDueLabel(note.nextReviewEpochMs),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isDue) palette.storyBar else palette.retrievalBar
                                        )
                                    }
                                    Text(
                                        text = note.topicTitle,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onOpenNote(note) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Open Reader")
                                        }
                                        Button(
                                            onClick = { onCompleteReview(note) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("mark_reviewed_${note.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Reviewed")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item(key = "error_reason_filters") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedReasonFilter == null,
                                    onClick = { selectedReasonFilter = null },
                                    label = { Text("All (${errorLogs.size})") }
                                )
                            }
                            items(ErrorReasonCode.entries, key = { it.code }) { code ->
                                FilterChip(
                                    selected = selectedReasonFilter == code.code,
                                    onClick = {
                                        selectedReasonFilter =
                                            if (selectedReasonFilter == code.code) null else code.code
                                    },
                                    label = { Text("${code.code} · ${code.title}") }
                                )
                            }
                        }
                    }

                    if (filteredErrors.isEmpty()) {
                        item(key = "empty_errors") {
                            EmptyRevisionCard("No Error Log entries yet. Miss a quiz MCQ inside any chapter and tap 'Add to Error Log' with N/C/F/R diagnosis.")
                        }
                    } else {
                        items(filteredErrors, key = { it.id }) { entry ->
                            val reason = ErrorReasonCode.fromCode(entry.reasonCode)
                            val mastered = entry.consecutiveCorrect >= 3
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (mastered) palette.retrievalBg else palette.confusionBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (mastered) palette.retrievalBar else palette.confusionBar
                                ),
                                modifier = Modifier.fillMaxWidth()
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
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (mastered) palette.retrievalBar else palette.confusionBar
                                        ) {
                                            Text(
                                                text = "${reason.code}: ${reason.title} · Streak ${entry.consecutiveCorrect}/3",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteErrorLog(entry.id) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Delete error entry"
                                            )
                                        }
                                    }

                                    Text(
                                        text = entry.question,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "উত্তর: ${entry.correctAnswer}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = palette.retrievalBar
                                    )
                                    if (entry.explanation.isNotBlank()) {
                                        Text(
                                            text = entry.explanation,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "Fix: ${reason.fixHint}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (!mastered) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Button(
                                            onClick = { onMasteryStep(entry) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("error_streak_btn_${entry.id}")
                                        ) {
                                            Text("Got it right today (+1 Streak)")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    item(key = "mnemonic_search") {
                        OutlinedTextField(
                            value = mnemonicSearch,
                            onValueChange = { mnemonicSearch = it },
                            placeholder = { Text("Search mnemonic register...") },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (filteredMnemonics.isEmpty()) {
                        item(key = "empty_mnemonics") {
                            EmptyRevisionCard("No saved mnemonics match your search. Generated chapters automatically register their mnemonics here to prevent collisions.")
                        }
                    } else {
                        items(filteredMnemonics, key = { it.id }) { mn ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.mnemonicBg,
                                border = BorderStroke(1.dp, palette.mnemonicBar),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${BcsSubjects.byId(mn.subjectId).shortLabel} · ${mn.topicTitle}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = palette.mnemonicBar,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${mn.score}/12",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = palette.mnemonicBar
                                            )
                                            IconButton(
                                                onClick = { onDeleteMnemonic(mn.id) },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.DeleteOutline,
                                                    contentDescription = "Delete mnemonic"
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = mn.device,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = mn.encodes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Mandatory Author Footer on RevisionScreen
            item(key = "author_footer") {
                AuthorFooterCard(
                    customPhotoPath = customPhotoPath,
                    photoVersion = photoVersion
                )
            }
        }
    }
}

@Composable
private fun EmptyRevisionCard(message: String) {
    val palette = LocalStudyBlockPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(18.dp)
        )
    }
}
