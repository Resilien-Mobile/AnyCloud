package com.baidaidai.anycloud.ui.viewmodel.things

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baidaidai.anycloud.application.intelligentlife.ObserveAssistantSelectionUseCase
import com.baidaidai.anycloud.application.intelligentlife.SyncAssistantProviderConfigUseCase
import com.baidaidai.anycloud.application.intelligentlife.SyncAssistantProviderUseCase
import com.baidaidai.anycloud.application.setting.ObserveOngoingStyleEnabledUseCase
import com.baidaidai.anycloud.application.setting.SyncOngoingStyleEnabledUseCase
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProvider
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProviderConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingScreenUiState(
    val isMenuExpanded: Boolean = false,
    val isApiKeyFocused: Boolean = false,
    val isApiKeyVisible: Boolean = false
)

@HiltViewModel
class SettingScreenViewModel @Inject constructor(
    observeOngoingStyleEnabledUseCase: ObserveOngoingStyleEnabledUseCase,
    private val syncOngoingStyleEnabledUseCase: SyncOngoingStyleEnabledUseCase,
    private val syncAssistantProviderUseCase: SyncAssistantProviderUseCase,
    observeAssistantSelectionUseCase: ObserveAssistantSelectionUseCase,
    private val syncAssistantProviderConfigUseCase: SyncAssistantProviderConfigUseCase
) : ViewModel() {

    // 状态
    private val _startScreenUiState = MutableStateFlow(SettingScreenUiState())
    val startScreenUiState = _startScreenUiState.asStateFlow()

    val assistantProviderConfig: StateFlow<AssistantProviderConfig?> = observeAssistantSelectionUseCase().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(
            stopTimeoutMillis = 0,
            replayExpirationMillis = 0
        ),
        initialValue = null
    )

    val isOngoingStyleEnabled: StateFlow<Boolean> = observeOngoingStyleEnabledUseCase().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = false
    )

    // 提供商
    fun syncAssistantProvider(
        provider: AssistantProvider
    ) {

        resetAssistantInteractionState()
        syncAssistantProviderUseCase(
            assistantProvider = provider
        )

    }

    fun syncMenuExpanded(
        isExpanded: Boolean
    ) {

        _startScreenUiState.update { state -> state.copy(isMenuExpanded = isExpanded) }

    }

    // 提供商配置
    fun syncAssistantProviderConfig(
        assistantProvider: AssistantProvider,
        apiKey: String,
        endpoint: String?,
        modelName: String?,
        onComplete: () -> Unit = {}
    ) {

        viewModelScope.launch {
            syncAssistantProviderConfigUseCase(
                assistantProvider = assistantProvider,
                apiKey = apiKey,
                endpoint = endpoint,
                modelName = modelName
            )
            onComplete()
        }

    }

    fun syncApiKeyFocused(
        isFocused: Boolean
    ) {

        _startScreenUiState.update { state -> state.copy(isApiKeyFocused = isFocused) }

    }

    fun syncApiKeyVisible(
        isVisible: Boolean
    ) {

        _startScreenUiState.update { state -> state.copy(isApiKeyVisible = isVisible) }

    }

    fun resetAssistantInteractionState() {

        _startScreenUiState.update { state ->
            state.copy(
                isMenuExpanded = false,
                isApiKeyFocused = false,
                isApiKeyVisible = false
            )
        }

    }

    // 通知
    fun syncOngoingStyleEnabled(
        isEnabled: Boolean
    ) {

        syncOngoingStyleEnabledUseCase(
            isEnabled = isEnabled
        )

    }
}
