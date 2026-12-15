package com.baidaidai.anycloud

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.baidaidai.anycloud.service.IntelligentPromptService
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.service.AnyCloudAccessibilityConnection

class IntelligentPromptTileActivity : Activity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )
        if (AnyCloudAccessibilityConnection.service == null) {
            Toast
                .makeText(
                    this,
                    R.string.intelligent_prompt_accessibility_required,
                    Toast.LENGTH_LONG
                )
                .show()
        } else {

            val intent = Intent(
                this,
                IntelligentPromptService::class.java
            ).putExtra(
                IntelligentPromptService.EXTRA_CAPTURE_SCREEN,
                true
            )

            startForegroundService(
                intent
            )

        }

        finish()

    }
}
