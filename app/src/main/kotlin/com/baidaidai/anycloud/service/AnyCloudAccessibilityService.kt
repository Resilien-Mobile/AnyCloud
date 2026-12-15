package com.baidaidai.anycloud.service

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Intent
import android.service.quicksettings.TileService
import android.view.accessibility.AccessibilityEvent

object AnyCloudAccessibilityConnection {

    @Volatile
    var service: AnyCloudAccessibilityService? = null
        internal set

}

@SuppressLint("AccessibilityPolicy")
class AnyCloudAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {

        super.onServiceConnected()
        AnyCloudAccessibilityConnection.service = this
        TileService.requestListeningState(
            this,
            ComponentName(this, IntelligentPromptTileService::class.java)
        )

    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {

        clearConnection()
        return super.onUnbind(intent)

    }

    override fun onDestroy() {

        clearConnection()
        super.onDestroy()

    }

    private fun clearConnection() {

        if (AnyCloudAccessibilityConnection.service === this) {
            AnyCloudAccessibilityConnection.service = null
            TileService.requestListeningState(
                this,
                ComponentName(this, IntelligentPromptTileService::class.java)
            )
        }

    }

}
