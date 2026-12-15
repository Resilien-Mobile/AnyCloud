package com.baidaidai.anycloud.service

import android.app.PendingIntent
import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class IntelligentPromptTileService : TileService() {

    override fun onStartListening() {

        super.onStartListening()
        qsTile?.apply {
            state = if (AnyCloudAccessibilityConnection.service != null) {
                Tile.STATE_ACTIVE
            } else {
                Tile.STATE_INACTIVE
            }
            updateTile()
        }

    }

    override fun onClick() {

        super.onClick()
        if (isLocked) {
            unlockAndRun { startCapture() }
        } else {
            startCapture()
        }

    }

    private fun startCapture() {

        val intent = Intent()
            .setClassName(
                this,
                "$packageName.IntelligentPromptTileActivity"
            )
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val pendingIntent = PendingIntent
            .getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
            )

        startActivityAndCollapse(pendingIntent)

    }

}
