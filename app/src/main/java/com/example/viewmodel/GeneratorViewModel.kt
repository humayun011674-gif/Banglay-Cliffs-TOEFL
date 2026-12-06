package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BcsSubjects
import com.example.data.FirestoreRepository
import com.example.data.MnemonicRegisterEntry
import com.example.data.NeuralWebAiService
import com.example.data.NoteRunMode
import com.example.data.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Drives the AI Note Studio screen: accepts subject, topic, run mode, optional class notes,
 * and optional Photo Picker bitmap, generates a Neural Web v2.2 chapter via Firebase AI Logic,
 * and saves it to the user's cloud Firestore library.
 */
class GeneratorViewModel(
    private val aiService: NeuralWebAiService,
    private val repository: FirestoreRepository,
    appContext: Context
) : ViewModel() {

    private val context = appContext.applicationContext

    private val _selectedSubjectId = MutableStateFlow("bangladesh_affairs")
    val selectedSubjectId: StateFlow<String> = _selectedSubjectId.asStateFlow()

    private val _topicInput = MutableStateFlow("")
    val topicInput: StateFlow<String> = _topicInput.asStateFlow()

    private val _selectedMode = MutableStateFlow(NoteRunMode.TOPIC_FROM_SCRATCH)
    val selectedMode: StateFlow<NoteRunMode> = _selectedMode.asStateFlow()

    private val _pastedSourceNotes = MutableStateFlow("")
    val pastedSourceNotes: StateFlow<String> = _pastedSourceNotes.asStateFlow()

    private val _attachedBitmap = MutableStateFlow<Bitmap?>(null)
    val attachedBitmap: StateFlow<Bitmap?> = _attachedBitmap.asStateFlow()

    private val _uiState = MutableStateFlow<GeneratorUiState>(GeneratorUiState.Idle)
    val uiState: StateFlow<GeneratorUiState> = _uiState.asStateFlow()

    fun selectSubject(subjectId: String) {
        _selectedSubjectId.value = subjectId
    }

    fun updateTopic(value: String) {
        _topicInput.value = value
    }

    fun selectMode(mode: NoteRunMode) {
        _selectedMode.value = mode
    }

    fun updatePastedNotes(value: String) {
        _pastedSourceNotes.value = value
    }

    fun attachImageFromUri(uri: Uri) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                }.getOrNull()
            }
            if (bitmap != null) {
                _attachedBitmap.value = bitmap
                if (_selectedMode.value == NoteRunMode.TOPIC_FROM_SCRATCH) {
                    _selectedMode.value = NoteRunMode.FULL_CHAPTER
                }
            }
        }
    }

    fun clearAttachedImage() {
        _attachedBitmap.value = null
    }

    fun resetStatus() {
        _uiState.value = GeneratorUiState.Idle
    }

    fun generateNote(
        profile: UserProfile?,
        existingMnemonics: List<MnemonicRegisterEntry>,
        onSavedNavigate: (String) -> Unit
    ) {
        val topic = _topicInput.value.trim()
        if (topic.isEmpty()) {
            _uiState.value = GeneratorUiState.Error("Please enter a BCS topic title first (e.g., ১৯৭১ মুক্তিযুদ্ধ, সংবিধান, বা আলো ও লেন্স)।")
            return
        }
        if (_uiState.value is GeneratorUiState.Generating) return

        val subject = BcsSubjects.byId(_selectedSubjectId.value)
        val mode = _selectedMode.value
        val sourceNotes = _pastedSourceNotes.value.trim()
        val bitmap = _attachedBitmap.value

        viewModelScope.launch {
            _uiState.value = GeneratorUiState.Generating(
                "Crafting ${subject.shortLabel} Neural Web chapter with Gemini..."
            )
            try {
                val generated = aiService.generateStudyNote(
                    subject = subject,
                    topic = topic,
                    mode = mode,
                    pastedSourceNotes = sourceNotes,
                    sourceImage = bitmap,
                    profile = profile,
                    existingMnemonics = existingMnemonics
                )

                _uiState.value = GeneratorUiState.Generating("Saving chapter & mnemonics to your cloud library...")
                val daysLeft = profile?.daysLeft ?: 90
                val saveResult = repository.saveGeneratedNote(generated, daysLeft)

                saveResult.fold(
                    onSuccess = { noteId ->
                        _uiState.value = GeneratorUiState.Generated(noteId, generated.topicTitle)
                        _topicInput.value = ""
                        _pastedSourceNotes.value = ""
                        _attachedBitmap.value = null
                        onSavedNavigate(noteId)
                    },
                    onFailure = { err ->
                        _uiState.value = GeneratorUiState.Error(
                            "Generated note could not be saved: ${err.message}"
                        )
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("GeneratorViewModel", "AI note generation failed", e)
                _uiState.value = GeneratorUiState.Error(
                    e.message ?: "Unable to generate note right now. Please check your connection and retry."
                )
            }
        }
    }
}
