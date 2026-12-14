package com.baidaidai.anycloud.ui.viewmodel.intelligent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baidaidai.anycloud.application.intelligentlife.ImportIntelligentPromptModelUseCase
import com.baidaidai.anycloud.application.intelligentlife.SyncIntelligentPromptSetupCompletedUseCase
import com.baidaidai.anycloud.domain.intelligentlife.error.IntelligentLifeError
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IntelligentPromptIntroUiState(
    val isImporting: Boolean = false,
    val isModelReady: Boolean = false,
    val isModelImportFailed: Boolean = false,
    val isCompleted: Boolean = false
)

@HiltViewModel
class IntelligentPromptIntroViewModel @Inject constructor(
    private val importIntelligentPromptModelUseCase: ImportIntelligentPromptModelUseCase,
    private val syncIntelligentPromptSetupCompletedUseCase: SyncIntelligentPromptSetupCompletedUseCase
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(IntelligentPromptIntroUiState())
    val uiState = mutableUiState.asStateFlow()

    private val mutableError = MutableSharedFlow<IntelligentLifeError?>(replay = 1)
    val error = mutableError.asSharedFlow()

    fun importModel(modelUri: String) {

        if (mutableUiState.value.isImporting) return
        mutableUiState.update {
            it.copy(
                isImporting = true,
                isModelReady = false,
                isModelImportFailed = false
            )
        }
        viewModelScope.launch {

            importIntelligentPromptModelUseCase(modelUri = modelUri)
                .onOk {
                    mutableUiState.update { it.copy(isImporting = false, isModelReady = true) }
                }
                .onErr { error ->
                    mutableUiState.update {
                        it.copy(
                            isImporting = false,
                            isModelImportFailed = true
                        )
                    }
                    mutableError.emit(value = error)
                }

        }

    }

    fun dismissError() {

        viewModelScope.launch {
            mutableError.emit(value = null)
        }

    }

    fun completeSetup() {

        if (!mutableUiState.value.isModelReady) return
        syncIntelligentPromptSetupCompletedUseCase(isCompleted = true)
        mutableUiState.update { it.copy(isCompleted = true) }

    }

}
