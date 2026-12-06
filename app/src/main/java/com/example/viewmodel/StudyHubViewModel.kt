package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ErrorLogEntry
import com.example.data.FirestoreRepository
import com.example.data.MnemonicRegisterEntry
import com.example.data.StudyNote
import com.example.data.UserProfile
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Primary authenticated ViewModel scoped per Firebase UID.
 * Uses strict two-tier Flow unwrapping so Firestore errors surface cleanly via UiState.Error.
 */
class StudyHubViewModel(
    private val uid: String,
    private val repository: FirestoreRepository,
    appContext: Context
) : ViewModel() {

    private val context = appContext.applicationContext

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(uid)
            .map { result ->
                result.fold(
                    onSuccess = { UiState.Success(it) },
                    onFailure = { UiState.Error(it.message ?: "Unable to load profile.") }
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = UiState.Loading
            )

    val notesState: StateFlow<UiState<List<StudyNote>>> =
        repository.observeNotes(uid)
            .map { result ->
                result.fold(
                    onSuccess = { UiState.Success(it) },
                    onFailure = { UiState.Error(it.message ?: "Unable to sync study notes.") }
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = UiState.Loading
            )

    val errorLogsState: StateFlow<UiState<List<ErrorLogEntry>>> =
        repository.observeErrorLogs(uid)
            .map { result ->
                result.fold(
                    onSuccess = { UiState.Success(it) },
                    onFailure = { UiState.Error(it.message ?: "Unable to load Error Log.") }
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = UiState.Loading
            )

    val mnemonicsState: StateFlow<UiState<List<MnemonicRegisterEntry>>> =
        repository.observeMnemonics(uid)
            .map { result ->
                result.fold(
                    onSuccess = { UiState.Success(it) },
                    onFailure = { UiState.Error(it.message ?: "Unable to load Mnemonic Register.") }
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = UiState.Loading
            )

    private val _authorPhotoPath = MutableStateFlow(existingAuthorPhotoPath())
    val authorPhotoPath: StateFlow<String?> = _authorPhotoPath.asStateFlow()

    private val _authorPhotoVersion = MutableStateFlow(0L)
    val authorPhotoVersion: StateFlow<Long> = _authorPhotoVersion.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureStarterSeeded()
                .onFailure { err ->
                    Log.w("StudyHubViewModel", "Starter seed skipped/failed: ${err.message}")
                }
        }
    }

    private fun existingAuthorPhotoPath(): String? {
        val file = File(context.filesDir, AUTHOR_PORTRAIT_FILENAME)
        return if (file.exists() && file.length() > 0L) file.absolutePath else null
    }

    fun updateAuthorPortraitFromUri(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val destFile = File(context.filesDir, AUTHOR_PORTRAIT_FILENAME)
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(destFile).use { output ->
                            input.copyTo(output)
                        }
                    } ?: error("Cannot read selected image")
                    destFile.absolutePath
                }
            }
            savedPath.fold(
                onSuccess = { path ->
                    _authorPhotoPath.value = path
                    _authorPhotoVersion.value = System.currentTimeMillis()
                    _snackbarMessages.tryEmit("Author portrait updated across all pages.")
                },
                onFailure = { err ->
                    _snackbarMessages.tryEmit("Could not update portrait: ${err.message}")
                }
            )
        }
    }

    fun resetAuthorPortraitToDefault() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val destFile = File(context.filesDir, AUTHOR_PORTRAIT_FILENAME)
                if (destFile.exists()) destFile.delete()
            }
            _authorPhotoPath.value = null
            _authorPhotoVersion.value = System.currentTimeMillis()
            _snackbarMessages.tryEmit("Restored default author portrait.")
        }
    }

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile).fold(
                onSuccess = {
                    _snackbarMessages.tryEmit("Learner Anchor Profile saved to cloud.")
                },
                onFailure = { err ->
                    _snackbarMessages.tryEmit("Failed to save profile: ${err.message}")
                }
            )
        }
    }

    fun completeNoteReview(note: StudyNote) {
        val daysLeft = (profileState.value as? UiState.Success)?.data?.daysLeft ?: 90
        viewModelScope.launch {
            repository.completeNoteReview(note, daysLeft).fold(
                onSuccess = {
                    _snackbarMessages.tryEmit("Review logged! Next spaced check-in scheduled.")
                },
                onFailure = { err ->
                    _snackbarMessages.tryEmit("Could not log review: ${err.message}")
                }
            )
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(noteId).fold(
                onSuccess = { _snackbarMessages.tryEmit("Study note deleted.") },
                onFailure = { err -> _snackbarMessages.tryEmit("Delete failed: ${err.message}") }
            )
        }
    }

    fun addErrorLog(entry: ErrorLogEntry) {
        viewModelScope.launch {
            repository.addErrorLog(entry).fold(
                onSuccess = { _snackbarMessages.tryEmit("Added to Error Log (${entry.reasonCode}).") },
                onFailure = { err -> _snackbarMessages.tryEmit("Could not save error: ${err.message}") }
            )
        }
    }

    fun markErrorMasteryStep(entry: ErrorLogEntry) {
        val nextStreak = (entry.consecutiveCorrect + 1).coerceAtMost(3)
        viewModelScope.launch {
            repository.updateErrorLogProgress(
                errorId = entry.id,
                reasonCode = entry.reasonCode,
                consecutiveCorrect = nextStreak
            ).fold(
                onSuccess = {
                    val msg = if (nextStreak >= 3) {
                        "Mastered (3/3 streak)!"
                    } else {
                        "Progress updated ($nextStreak/3 streak)."
                    }
                    _snackbarMessages.tryEmit(msg)
                },
                onFailure = { err ->
                    _snackbarMessages.tryEmit("Update failed: ${err.message}")
                }
            )
        }
    }

    fun deleteErrorLog(errorId: String) {
        viewModelScope.launch {
            repository.deleteErrorLog(errorId).fold(
                onSuccess = { _snackbarMessages.tryEmit("Removed from Error Log.") },
                onFailure = { err -> _snackbarMessages.tryEmit("Delete failed: ${err.message}") }
            )
        }
    }

    fun deleteMnemonic(mnemonicId: String) {
        viewModelScope.launch {
            repository.deleteMnemonic(mnemonicId).fold(
                onSuccess = { _snackbarMessages.tryEmit("Mnemonic removed from register.") },
                onFailure = { err -> _snackbarMessages.tryEmit("Delete failed: ${err.message}") }
            )
        }
    }

    companion object {
        const val AUTHOR_PORTRAIT_FILENAME = "author_portrait.jpg"
    }
}
