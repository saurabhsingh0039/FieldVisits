package com.saurabharunima.fieldvisits.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saurabharunima.fieldvisits.data.VisitRepository
import com.saurabharunima.fieldvisits.data.local.VisitEntity
import com.saurabharunima.fieldvisits.data.remote.FakeVisitApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodayVisitsViewModel(
    private val visitRepository: VisitRepository,
    private val visitApi: FakeVisitApi
) : ViewModel() {

    val todayVisits: StateFlow<List<VisitEntity>> = visitRepository.todayVisits
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val isOffline: Boolean
        get() = visitApi.forceOffline

    fun setSimulateOffline(offline: Boolean) {
        visitApi.forceOffline = offline
    }

    fun syncNow() {
        viewModelScope.launch {
            visitRepository.triggerManualSync()
        }
    }
}
