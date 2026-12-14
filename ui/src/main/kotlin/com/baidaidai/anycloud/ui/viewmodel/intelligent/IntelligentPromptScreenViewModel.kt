package com.baidaidai.anycloud.ui.viewmodel.intelligent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baidaidai.anycloud.application.intelligentlife.DeleteIntelligentPromptUseCase
import com.baidaidai.anycloud.application.intelligentlife.ObserveIntelligentPromptsUseCase
import com.baidaidai.anycloud.application.intelligentlife.GetIntelligentPromptSetupCompletedUseCase
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPromptRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class IntelligentPromptScreenViewModel @Inject constructor(
    observeIntelligentPromptsUseCase: ObserveIntelligentPromptsUseCase,
    private val getIntelligentPromptSetupCompletedUseCase: GetIntelligentPromptSetupCompletedUseCase,
    private val deleteIntelligentPromptUseCase: DeleteIntelligentPromptUseCase
) : ViewModel() {

    val intelligentPromptList = observeIntelligentPromptsUseCase().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun getIntelligentPromptSetupCompleted(): Boolean {

        val isCompleted = getIntelligentPromptSetupCompletedUseCase()
        return isCompleted

    }

    fun deleteIntelligentPrompt(
        record: IntelligentPromptRecord
    ) {

        viewModelScope.launch {
            deleteIntelligentPromptUseCase(id = record.id)
        }

    }

}
