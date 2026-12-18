package com.saurabharunima.fieldvisits.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saurabharunima.fieldvisits.data.VisitRepository
import com.saurabharunima.fieldvisits.data.local.Outcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LogVisitUiState(
    val shopName: String = "",
    val outcome: Outcome? = null,
    val note: String = "",
    val photoPath: String? = null,
    val isSaved: Boolean = false
) {
    val isValid: Boolean
        get() = shopName.isNotBlank() && outcome != null
}

class LogVisitViewModel(
    private val visitRepository: VisitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LogVisitUiState())
    val uiState: StateFlow<LogVisitUiState> = _uiState.asStateFlow()

    fun onShopNameChanged(name: String) {
        _uiState.update { it.copy(shopName = name) }
    }

    fun onOutcomeSelected(outcome: Outcome) {
        _uiState.update { it.copy(outcome = outcome) }
    }

    fun onNoteChanged(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun onPhotoCaptured(path: String?) {
        _uiState.update { it.copy(photoPath = path) }
    }

    fun saveVisit(onSuccess: () -> Unit) {
        val currentState = _uiState.value
        if (!currentState.isValid) return

        viewModelScope.launch {
            visitRepository.saveVisit(
                shopName = currentState.shopName,
                outcome = currentState.outcome!!,
                note = currentState.note,
                photoPath = currentState.photoPath
            )
            _uiState.update { it.copy(isSaved = true) }
            onSuccess()
        }
    }
}
