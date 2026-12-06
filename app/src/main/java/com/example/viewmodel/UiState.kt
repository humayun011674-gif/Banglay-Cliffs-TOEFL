package com.example.viewmodel

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface GeneratorUiState {
    data object Idle : GeneratorUiState
    data class Generating(val stageMessage: String) : GeneratorUiState
    data class Generated(val noteId: String, val topicTitle: String) : GeneratorUiState
    data class Error(val message: String) : GeneratorUiState
}
