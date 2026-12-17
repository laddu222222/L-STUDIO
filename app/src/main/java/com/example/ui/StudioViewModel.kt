package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.model.BriefCategory
import com.example.model.StudioBrief
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

sealed interface StudioUiState {
    data object Loading : StudioUiState
    data class Ready(
        val briefs: List<StudioBrief> = emptyList(),
        val selectedCategory: BriefCategory? = null,
        val isComposerVisible: Boolean = false
    ) : StudioUiState {
        val visibleBriefs: List<StudioBrief>
            get() {
                val filtered = if (selectedCategory == null) {
                    briefs
                } else {
                    briefs.filter { it.category == selectedCategory }
                }
                return filtered.sortedByDescending { it.isPinned }
            }
    }
}

class StudioViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<StudioUiState>(StudioUiState.Ready())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun selectCategory(category: BriefCategory?) {
        _uiState.update { state ->
            when (state) {
                is StudioUiState.Ready -> state.copy(selectedCategory = category)
                StudioUiState.Loading -> state
            }
        }
    }

    fun setComposerVisible(visible: Boolean) {
        _uiState.update { state ->
            when (state) {
                is StudioUiState.Ready -> state.copy(isComposerVisible = visible)
                StudioUiState.Loading -> state
            }
        }
    }

    fun addBrief(title: String, notes: String, category: BriefCategory) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val newBrief = StudioBrief(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            notes = notes.trim(),
            category = category,
            isPinned = false,
            createdAtLabel = LocalTime.now().format(timeFormatter)
        )
        _uiState.update { state ->
            when (state) {
                is StudioUiState.Ready -> state.copy(
                    briefs = listOf(newBrief) + state.briefs,
                    isComposerVisible = false
                )
                StudioUiState.Loading -> state
            }
        }
    }

    fun togglePin(id: String) {
        _uiState.update { state ->
            when (state) {
                is StudioUiState.Ready -> state.copy(
                    briefs = state.briefs.map { brief ->
                        if (brief.id == id) brief.copy(isPinned = !brief.isPinned) else brief
                    }
                )
                StudioUiState.Loading -> state
            }
        }
    }

    fun deleteBrief(id: String) {
        _uiState.update { state ->
            when (state) {
                is StudioUiState.Ready -> state.copy(
                    briefs = state.briefs.filterNot { it.id == id }
                )
                StudioUiState.Loading -> state
            }
        }
    }

    fun findBrief(id: String): StudioBrief? {
        val current = _uiState.value
        return if (current is StudioUiState.Ready) {
            current.briefs.firstOrNull { it.id == id }
        } else {
            null
        }
    }
}
