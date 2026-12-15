package com.baidaidai.anycloud

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.baidaidai.anycloud.ui.layout.intro.AnyCloudIntroLayout
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class IntroActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AnyCloudTheme {
                AnyCloudIntroLayout(
                    onExit = this::finish,
                )
            }
        }

    }

}
