package com.codeway.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeway.core.analytics.AnalyticsEvents
import com.codeway.core.analytics.AnalyticsParams
import com.codeway.core.analytics.AnalyticsTracker
import com.codeway.core.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingPage(
    val titleRes: Int,
    val descriptionRes: Int,
    val illustrationRes: Int? = null // drawable resource
)

data class OnboardingUiState(
    val pages: List<OnboardingPage> = emptyList(),
    val currentPage: Int = 0,
    val isLastPage: Boolean = false,
    val isCompleted: Boolean = false
)

sealed interface OnboardingEvent {
    data object NextPage : OnboardingEvent
    data object PreviousPage : OnboardingEvent
    data object Skip : OnboardingEvent
    data object Complete : OnboardingEvent
    data class PageChanged(val index: Int) : OnboardingEvent
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        loadPages()
        analyticsTracker.trackEvent(AnalyticsEvents.ONBOARDING_STARTED)
    }

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            is OnboardingEvent.NextPage -> nextPage()
            is OnboardingEvent.PreviousPage -> previousPage()
            is OnboardingEvent.Skip -> skip()
            is OnboardingEvent.Complete -> complete()
            is OnboardingEvent.PageChanged -> {
                _uiState.update {
                    it.copy(
                        currentPage = event.index,
                        isLastPage = event.index == it.pages.size - 1
                    )
                }
                analyticsTracker.trackEvent(
                    AnalyticsEvents.ONBOARDING_PAGE_VIEWED,
                    mapOf(AnalyticsParams.PAGE_INDEX to event.index)
                )
            }
        }
    }

    private fun loadPages() {
        // Default onboarding pages - customize per project
        val pages = listOf(
            OnboardingPage(
                titleRes = com.codeway.core.ui.R.string.onboarding_page1_title,
                descriptionRes = com.codeway.core.ui.R.string.onboarding_page1_description
            ),
            OnboardingPage(
                titleRes = com.codeway.core.ui.R.string.onboarding_page2_title,
                descriptionRes = com.codeway.core.ui.R.string.onboarding_page2_description
            ),
            OnboardingPage(
                titleRes = com.codeway.core.ui.R.string.onboarding_page3_title,
                descriptionRes = com.codeway.core.ui.R.string.onboarding_page3_description
            )
        )
        _uiState.update { it.copy(pages = pages) }
    }

    private fun nextPage() {
        val current = _uiState.value.currentPage
        val total = _uiState.value.pages.size
        if (current < total - 1) {
            _uiState.update {
                it.copy(
                    currentPage = current + 1,
                    isLastPage = current + 1 == total - 1
                )
            }
        } else {
            complete()
        }
    }

    private fun previousPage() {
        val current = _uiState.value.currentPage
        if (current > 0) {
            _uiState.update { it.copy(currentPage = current - 1, isLastPage = false) }
        }
    }

    private fun skip() {
        analyticsTracker.trackEvent(AnalyticsEvents.ONBOARDING_SKIPPED)
        markCompleted()
    }

    private fun complete() {
        analyticsTracker.trackEvent(AnalyticsEvents.ONBOARDING_COMPLETED)
        markCompleted()
    }

    private fun markCompleted() {
        viewModelScope.launch {
            sessionManager.completeOnboarding()
            _uiState.update { it.copy(isCompleted = true) }
        }
    }
}
