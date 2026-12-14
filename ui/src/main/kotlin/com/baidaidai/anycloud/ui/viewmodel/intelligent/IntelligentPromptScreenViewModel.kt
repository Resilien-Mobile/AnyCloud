package com.baidaidai.anycloud.ui.viewmodel.intelligent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baidaidai.anycloud.application.intelligentlife.ObserveIntelligentPromptsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class IntelligentPromptScreenViewModel @Inject constructor(
    observeIntelligentPromptsUseCase: ObserveIntelligentPromptsUseCase
) : ViewModel() {

    val intelligentPromptList = observeIntelligentPromptsUseCase().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

}
