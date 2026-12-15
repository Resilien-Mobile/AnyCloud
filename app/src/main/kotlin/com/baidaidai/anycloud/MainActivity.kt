package com.baidaidai.anycloud

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.baidaidai.anycloud.application.clipboard.ObserveClipboardContentUseCase
import com.baidaidai.anycloud.application.clipboard.ParseClipboardUseCase
import com.baidaidai.anycloud.application.intelligentlife.SyncIntelligentPromptUseCase
import com.baidaidai.anycloud.application.setting.SyncClipboardListeningEnabledUseCase
import com.baidaidai.anycloud.application.setting.GetAnyCloudIntroCompletedUseCase
import com.baidaidai.anycloud.ui.screen.StartScreenContainer
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme
import dagger.Lazy
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class AnyCloudApplication : Application() {

    @Inject
    lateinit var observeClipboardContentUseCase: ObserveClipboardContentUseCase
    @Inject
    lateinit var parseClipboardUseCase: ParseClipboardUseCase
    @Inject
    lateinit var syncClipboardListeningEnabledUseCase: SyncClipboardListeningEnabledUseCase
    @Inject
    lateinit var syncIntelligentPromptUseCase: Lazy<SyncIntelligentPromptUseCase>

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        applicationScope.launch {
            syncClipboardListeningEnabledUseCase()
            observeClipboardContentUseCase().collectLatest { clipboardContent ->
                parseClipboardUseCase(clipboardContent)
            }
        }

        applicationScope.launch {
            // 触发依赖链构造：AssistantApiLocally.init { initializeLlmEngine() }
            // 会在 IO 线程上预加载引擎，并顺带确保 files/models 模型目录存在。
            syncIntelligentPromptUseCase.get()
        }
    }
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var getAnyCloudIntroCompletedUseCase: GetAnyCloudIntroCompletedUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!getAnyCloudIntroCompletedUseCase()) {
            startActivity(
                Intent(
                    this,
                    IntroActivity::class.java
                )
            )
            finish()
            return
        }

        enableEdgeToEdge()
        setContent {
            AnyCloudTheme {
                StartScreenContainer()
            }
        }

        // Registration PowerCloud Live Update Notification Permission
        val powerCloudChannelID = this.getString(R.string.powercloud_liveupdate_notification_channel_id)
        val powerCloudName = this.getString(R.string.powercloud_liveupdate_notification_channel_name)
        val powerCloudDescriptionText = "Enable PowerCloud LiveUpdate"
        val powerCloudImportance = NotificationManager.IMPORTANCE_HIGH
        val powerCloudLiveUpdateChannel = NotificationChannel(powerCloudChannelID ,powerCloudName, powerCloudImportance).apply {
            description = powerCloudDescriptionText
        }

        // Registration AnyCloud Ongoing Notification Permission
        val anyCloudOngoingChannelID = this.getString(R.string.anycloud_ongoing_notification_channel_id)
        val anyCloudOngoingName = this.getString(R.string.anycloud_ongoing_notification_channel_name)
        val anyCloudOngoingDescriptionText = "Enable AnyCloud Ongoing Notification"
        val anyCloudOngoingImportance = NotificationManager.IMPORTANCE_HIGH
        val anyCloudOngoingChannel = NotificationChannel(anyCloudOngoingChannelID ,anyCloudOngoingName, anyCloudOngoingImportance).apply {
            description = anyCloudOngoingDescriptionText
        }

        // Registration AnyCloud Live Update Notification Permission
        val anyCloudLiveUpdateChannelID = this.getString(R.string.anycloud_liveupdate_notification_channel_id)
        val anyCloudLiveUpdateName = this.getString(R.string.anycloud_liveupdate_notification_channel_name)
        val anyCloudLiveUpdateDescriptionText = "Enable TaskCloud LiveUpdate Notification"
        val anyCloudLiveUpdateImportance = NotificationManager.IMPORTANCE_HIGH
        val anyCloudLiveUpdateChannel = NotificationChannel(anyCloudLiveUpdateChannelID ,anyCloudLiveUpdateName, anyCloudLiveUpdateImportance).apply {
            description = anyCloudLiveUpdateDescriptionText
        }

        // Registration Pilot Notification Permission
        val pilotNotificationChannelID = "100"
        val pilotNotificationName = "Pilot"
        val pilotNotificationDescriptionText = "Enable Pilot Notification"
        val pilotNotificationImportance = NotificationManager.IMPORTANCE_HIGH
        val pilotNotificationChannel = NotificationChannel(pilotNotificationChannelID, pilotNotificationName, pilotNotificationImportance).apply {
            description = pilotNotificationDescriptionText
        }

        // Register the channel with the system.
        val notificationManager: NotificationManager =
            this.getSystemService(NotificationManager::class.java) as NotificationManager

        notificationManager.createNotificationChannel(powerCloudLiveUpdateChannel)
        notificationManager.createNotificationChannel(anyCloudOngoingChannel)
        notificationManager.createNotificationChannel(anyCloudLiveUpdateChannel)
        notificationManager.createNotificationChannel(pilotNotificationChannel)
    }
}
