package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BcsSubjects
import com.example.data.MnemonicRegisterEntry
import com.example.data.NoteRunMode
import com.example.data.UserProfile
import com.example.ui.components.AuthorFooterCard
import com.example.ui.theme.LocalStudyBlockPalette
import com.example.viewmodel.GeneratorUiState
import com.example.viewmodel.GeneratorViewModel

@Composable
fun GenerateScreen(
    viewModel: GeneratorViewModel,
    profile: UserProfile?,
    existingMnemonics: List<MnemonicRegisterEntry>,
    customPhotoPath: String?,
    photoVersion: Long,
    onNoteGenerated: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalStudyBlockPalette.current
    val selectedSubjectId by viewModel.selectedSubjectId.collectAsStateWithLifecycle()
    val topicInput by viewModel.topicInput.collectAsStateWithLifecycle()
    val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
    val pastedNotes by viewModel.pastedSourceNotes.collectAsStateWithLifecycle()
    val attachedBitmap by viewModel.attachedBitmap.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val selectedSubject = BcsSubjects.byId(selectedSubjectId)
    val isGenerating = uiState is GeneratorUiState.Generating

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.attachImageFromUri(uri)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("generate_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "studio_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "AI NOTE STUDIO · NEURAL WEB v2.2",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Generate BCS Study Chapter",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "English structural headings with clear Bengali (চলিত ভাষা) prose, arrow maps, practical mnemonics, and 4-point Exam Radar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Subject selector
        item(key = "subject_picker") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "1. BCS Subject (50th BCS 200-Mark Syllabus)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BcsSubjects.all, key = { it.id }) { subject ->
                        FilterChip(
                            selected = subject.id == selectedSubjectId,
                            onClick = { viewModel.selectSubject(subject.id) },
                            label = { Text("${subject.shortLabel} (${subject.marks50thBcs})") },
                            modifier = Modifier.testTag("gen_subject_${subject.id}")
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.neuralWebBg,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${selectedSubject.nameEn} (${selectedSubject.nameBn}) · Tools: ${selectedSubject.leadTools}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.neuralWebBar,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Topic input
        item(key = "topic_input") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "2. Topic Title",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                OutlinedTextField(
                    value = topicInput,
                    onValueChange = { viewModel.updateTopic(it) },
                    label = { Text("Enter topic (e.g., ১৯৭১ মুক্তিযুদ্ধ, সংবিধানের মৌলিক অধিকার, আলোর প্রতিসরণ)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    enabled = !isGenerating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gen_topic_input")
                )
            }
        }

        // Run Mode selector
        item(key = "mode_selector") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "3. Generation Mode",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NoteRunMode.entries, key = { it.code }) { mode ->
                        FilterChip(
                            selected = mode == selectedMode,
                            onClick = { viewModel.selectMode(mode) },
                            label = { Text(mode.displayLabel) },
                            modifier = Modifier.testTag("gen_mode_${mode.code}")
                        )
                    }
                }
                Text(
                    text = selectedMode.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Optional Pasted Class Notes & Photo Picker
        item(key = "source_material") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "4. Optional Source Notes or Notebook Photo",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                OutlinedTextField(
                    value = pastedNotes,
                    onValueChange = { viewModel.updatePastedNotes(it) },
                    label = { Text("Paste class notes / lecture bullets (preserved 100%)") },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    enabled = !isGenerating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gen_source_notes_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isGenerating,
                        modifier = Modifier.testTag("gen_pick_photo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (attachedBitmap == null) "Attach Note Photo" else "Change Photo")
                    }

                    if (attachedBitmap != null) {
                        IconButton(
                            onClick = { viewModel.clearAttachedImage() },
                            enabled = !isGenerating
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Remove attached photo"
                            )
                        }
                    }
                }

                attachedBitmap?.let { bmp ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Attached study note photo preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Status / Error Feedback
        if (uiState is GeneratorUiState.Error) {
            item(key = "error_banner") {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = (uiState as GeneratorUiState.Error).message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        if (uiState is GeneratorUiState.Generating) {
            item(key = "generating_card") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.storyBg,
                    border = BorderStroke(1.dp, palette.storyBar),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = palette.storyBar,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Building Neural Web Chapter",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.storyBar
                            )
                            Text(
                                text = (uiState as GeneratorUiState.Generating).stageMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Primary Generate CTA
        item(key = "generate_cta") {
            Button(
                onClick = {
                    viewModel.generateNote(
                        profile = profile,
                        existingMnemonics = existingMnemonics,
                        onSavedNavigate = onNoteGenerated
                    )
                },
                enabled = !isGenerating,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("generate_chapter_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isGenerating) "Generating..." else "Generate Neural Web Chapter",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        // Mandatory Author Footer on GenerateScreen
        item(key = "author_footer") {
            AuthorFooterCard(
                customPhotoPath = customPhotoPath,
                photoVersion = photoVersion
            )
        }
    }
}
