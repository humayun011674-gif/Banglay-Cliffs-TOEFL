package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BcsSubjects
import com.example.data.ErrorLogEntry
import com.example.data.SpacedRevisionCalculator
import com.example.data.StudyNote
import com.example.ui.components.AuthorFooterCard
import com.example.ui.theme.LocalStudyBlockPalette
import kotlinx.coroutines.launch

private data class ReaderSectionSpec(
    val id: String,
    val pillLabel: String
)

/**
 * Interactive Neural Web v2.2 Chapter Reader implementing Addendum A1:
 * - Static top chapter header scrolls completely away.
 * - HARD-LOCKED single-row slim sticky pill strip (`stickyHeader`) with zero extra controls.
 * - Real-time scroll-spy highlighting & centering of active section pill.
 * - AuthorFooterCard rendered at the bottom of every chapter.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteReaderScreen(
    note: StudyNote,
    customPhotoPath: String?,
    photoVersion: Long,
    onBack: () -> Unit,
    onCompleteReview: (StudyNote) -> Unit,
    onAddErrorLog: (ErrorLogEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val palette = LocalStudyBlockPalette.current
    val subject = BcsSubjects.byId(note.subjectId)
    val listState = rememberLazyListState()
    val pillRowState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val sections = remember(note) {
        buildList {
            add(ReaderSectionSpec("topic_card", "Topic Card"))
            if (note.preTestItems.isNotEmpty()) add(ReaderSectionSpec("pre_test", "Pre-Test"))
            if (note.hookQuestion.isNotBlank() || note.storyBody.isNotBlank()) {
                add(ReaderSectionSpec("story", "Story"))
            }
            if (note.mapNodes.isNotEmpty()) add(ReaderSectionSpec("big_map", "Big Picture"))
            if (note.keyTerms.isNotEmpty()) add(ReaderSectionSpec("key_terms", "Key Terms"))
            if (note.factCards.isNotEmpty()) add(ReaderSectionSpec("core", "Core Concepts"))
            if (note.causeEffectChains.isNotEmpty()) add(ReaderSectionSpec("cause_effect", "Cause → Effect"))
            if (note.neuralWebHubs.isNotEmpty() || note.bridgeList.isNotEmpty()) {
                add(ReaderSectionSpec("neural_web", "Neural Web"))
            }
            if (note.mnemonics.isNotEmpty()) add(ReaderSectionSpec("mnemonics", "Mnemonics"))
            if (note.confusionBreakers.isNotEmpty()) add(ReaderSectionSpec("confusion", "Confusion"))
            if (note.examRadarItems.isNotEmpty()) add(ReaderSectionSpec("exam_radar", "Exam Radar"))
            if (note.cadreInsight.isNotBlank()) add(ReaderSectionSpec("cadre", "Cadre Insight"))
            if (note.retrievalMcqs.isNotEmpty() || note.retrievalWhyQuestions.isNotEmpty() || note.retrievalCuedItems.isNotEmpty()) {
                add(ReaderSectionSpec("retrieval", "Retrieval"))
            }
            if (note.quickRevisionLines.isNotEmpty()) add(ReaderSectionSpec("quick_rev", "Quick Rev"))
            if (note.sources.isNotEmpty()) add(ReaderSectionSpec("sources", "Sources"))
        }
    }

    // Item 0 = static top chapter header, Item 1 = sticky pill bar, Items 2..N = sections
    val sectionStartIndex = 2

    val activeSectionIndex by remember(sections) {
        derivedStateOf {
            val firstIdx = listState.firstVisibleItemIndex
            val raw = firstIdx - sectionStartIndex
            raw.coerceIn(0, (sections.size - 1).coerceAtLeast(0))
        }
    }

    LaunchedEffect(activeSectionIndex) {
        if (sections.isNotEmpty()) {
            pillRowState.animateScrollToItem(activeSectionIndex)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("note_reader_list"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 0. Static Top Chapter Header (scrolls completely off-screen per Addendum A1)
        item(key = "chapter_static_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back to library"
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${subject.nameEn} · ${subject.marks50thBcs}m",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = note.topicTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        repeat(note.importanceStars.coerceIn(1, 5)) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${note.studyTimeMinutes} min · Reviewed ${note.reviewCount}×",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = { onCompleteReview(note) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("reader_mark_reviewed_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = SpacedRevisionCalculator.formatDueLabel(note.nextReviewEpochMs),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
            HorizontalDivider(color = palette.hairline)
        }

        // 1. HARD-LOCKED Single-Row Slim Sticky Toggle Bar (Addendum A1)
        // Strictly ONE slim horizontal pill strip — zero extra rows, search inputs, or utility icons.
        stickyHeader(key = "slim_sticky_section_bar") {
            Surface(
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.97f),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("slim_sticky_toggle_bar")
            ) {
                Column {
                    LazyRow(
                        state = pillRowState,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(sections, key = { _, s -> s.id }) { idx, spec ->
                            val isActive = idx == activeSectionIndex
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isActive) MaterialTheme.colorScheme.primary else palette.hairline
                                ),
                                modifier = Modifier
                                    .clickable {
                                        scope.launch {
                                            listState.animateScrollToItem(sectionStartIndex + idx)
                                        }
                                    }
                                    .testTag("sticky_pill_${spec.id}")
                            ) {
                                Text(
                                    text = spec.pillLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isActive) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = palette.hairline)
                }
            }
        }

        // 2..N. Dynamic Neural Web Study Sections
        sections.forEach { spec ->
            item(key = spec.id) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    when (spec.id) {
                        "topic_card" -> TopicCardSection(note)
                        "pre_test" -> PreTestSection(note)
                        "story" -> HookAndStorySection(note)
                        "big_map" -> BigPictureMapSection(note)
                        "key_terms" -> KeyTermsSection(note)
                        "core" -> CoreConceptsSection(note)
                        "cause_effect" -> CauseEffectSection(note)
                        "neural_web" -> NeuralWebSection(note)
                        "mnemonics" -> MnemonicsSection(note)
                        "confusion" -> ConfusionBreakerSection(note)
                        "exam_radar" -> ExamRadarSection(note)
                        "cadre" -> CadreInsightSection(note)
                        "retrieval" -> RetrievalCheckSection(note, onAddErrorLog)
                        "quick_rev" -> QuickRevisionSection(note)
                        "sources" -> SourcesSection(note)
                    }
                }
            }
        }

        // Mandatory Author Footer at the end of EVERY chapter page
        item(key = "reader_author_footer") {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Spacer(modifier = Modifier.height(6.dp))
                AuthorFooterCard(
                    customPhotoPath = customPhotoPath,
                    photoVersion = photoVersion
                )
            }
        }
    }
}
