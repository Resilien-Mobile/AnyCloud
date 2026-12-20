package com.baidaidai.anycloud.data.setting.repository

import android.content.Context
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Singleton
class SettingRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val sharedPreferences = context.getSharedPreferences(
        "any_cloud_settings",
        Context.MODE_PRIVATE
    )
    private val ongoingStyleEnabledKey = "is_ongoing_style_enabled"
    private val clipboardListeningEnabledKey = "is_clipboard_listening_enabled"
    private val intelligentPromptSetupCompletedKey = "is_intelligent_prompt_setup_completed"
    private val anyCloudIntroCompletedKey = "is_anycloud_intro_completed"
    private val assistantProviderKey = "assistant_provider"
    private val isOngoingStyleEnabledFlow = MutableStateFlow(
        sharedPreferences.getBoolean(
            ongoingStyleEnabledKey,
            false
        )
    )
    private val isClipboardListeningEnabledFlow = MutableStateFlow(
        sharedPreferences.getBoolean(
            clipboardListeningEnabledKey,
            false
        )
    )
    private val assistantProviderFlow = MutableStateFlow(
        sharedPreferences.getString(
            assistantProviderKey,
            AssistantProvider.LOCALLY.name
        ).let { providerName ->
            AssistantProvider
                .entries
                .firstOrNull { provider ->
                    provider.name == providerName
                } ?: AssistantProvider.LOCALLY
        }
    )

    fun observeAssistantProvider(): Flow<AssistantProvider> {

        return assistantProviderFlow.asStateFlow()

    }

    fun getAssistantProvider(): AssistantProvider {

        return assistantProviderFlow.value

    }

    fun syncAssistantProvider(
        provider: AssistantProvider
    ) {

        assistantProviderFlow.value = provider
        sharedPreferences.edit {
            putString(assistantProviderKey, provider.name)
        }

    }

    fun observeOngoingStyleEnabled(): Flow<Boolean> {
        val ongoingStyleEnabledFlow = isOngoingStyleEnabledFlow.asStateFlow()

        return ongoingStyleEnabledFlow
    }

    fun observeClipboardListeningEnabled(): Flow<Boolean> {
        val clipboardListeningEnabledFlow = isClipboardListeningEnabledFlow.asStateFlow()

        return clipboardListeningEnabledFlow
    }

    fun getIntelligentPromptSetupCompleted(): Boolean {

        val isCompleted = sharedPreferences.getBoolean(
            intelligentPromptSetupCompletedKey,
            false
        )
        return isCompleted

    }

    fun getAnyCloudIntroCompleted(): Boolean {

        val isCompleted = sharedPreferences.getBoolean(
            anyCloudIntroCompletedKey,
            false
        )
        return isCompleted

    }

    fun syncOngoingStyleEnabled(
        isEnabled: Boolean
    ) {
        isOngoingStyleEnabledFlow.value = isEnabled

        sharedPreferences.edit {
            putBoolean(ongoingStyleEnabledKey, isEnabled)
        }
    }

    fun syncClipboardListeningEnabled(
        isEnabled: Boolean
    ) {
        isClipboardListeningEnabledFlow.value = isEnabled

        sharedPreferences.edit {
            putBoolean(clipboardListeningEnabledKey, isEnabled)
        }
    }

    fun syncIntelligentPromptSetupCompleted(
        isCompleted: Boolean
    ) {

        sharedPreferences.edit {
            putBoolean(intelligentPromptSetupCompletedKey, isCompleted)
        }

    }

    fun syncAnyCloudIntroCompleted(
        isCompleted: Boolean
    ) {

        sharedPreferences.edit {
            putBoolean(anyCloudIntroCompletedKey, isCompleted)
        }

    }
}
