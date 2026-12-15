package com.baidaidai.anycloud.ui.viewmodel.intro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baidaidai.anycloud.application.setting.SyncAnyCloudIntroCompletedUseCase
import com.baidaidai.anycloud.application.shizuku.EnsureShizukuPermissionUseCase
import com.baidaidai.anycloud.application.shizuku.ObserveShizukuStatusUseCase
import com.baidaidai.anycloud.domain.shizuku.ShizukuStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IntroPermissionsScreenUiState(
    val areNotificationsEnabled: Boolean = false,
    val isMicrophoneGranted: Boolean = false,
    val isBatteryUnrestricted: Boolean = false,
    val isScreenshotAccessibilityEnabled: Boolean = false
)

@HiltViewModel
class IntroPermissionsScreenViewModel @Inject constructor(
    observeShizukuStatusUseCase: ObserveShizukuStatusUseCase,
    private val ensureShizukuPermissionUseCase: EnsureShizukuPermissionUseCase,
    private val syncAnyCloudIntroCompletedUseCase: SyncAnyCloudIntroCompletedUseCase
) : ViewModel() {


    private val _uiState = MutableStateFlow(IntroPermissionsScreenUiState())
    val uiState = _uiState.asStateFlow()

    val shizukuStatus = observeShizukuStatusUseCase().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = ShizukuStatus.UNAVAILABLE
    )

    fun syncPermissionStatus(
        areNotificationsEnabled: Boolean,
        isMicrophoneGranted: Boolean,
        isBatteryUnrestricted: Boolean,
        isScreenshotAccessibilityEnabled: Boolean
    ) {

        _uiState.update { state ->
            state.copy(
                areNotificationsEnabled = areNotificationsEnabled,
                isMicrophoneGranted = isMicrophoneGranted,
                isBatteryUnrestricted = isBatteryUnrestricted,
                isScreenshotAccessibilityEnabled = isScreenshotAccessibilityEnabled
            )
        }

    }

    fun requestShizukuPermission() {

        viewModelScope.launch {
            ensureShizukuPermissionUseCase()
        }

    }

    fun completeIntro() {

        syncAnyCloudIntroCompletedUseCase(isCompleted = true)

    }

}
