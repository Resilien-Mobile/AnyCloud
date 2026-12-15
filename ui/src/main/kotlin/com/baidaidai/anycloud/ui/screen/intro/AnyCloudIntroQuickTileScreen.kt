package com.baidaidai.anycloud.ui.screen.intro

import android.app.StatusBarManager
import android.content.ComponentName
import android.graphics.drawable.Icon as AndroidIcon
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.component.common.VerticalSpacer
import com.baidaidai.anycloud.ui.component.intro.AnyCloudIntroQuickTileCard

@Composable
fun AnyCloudIntroQuickTileScreen(
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    Column(
        modifier = modifier
            .verticalScroll(state = rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(id = R.drawable.material_symbols_lightbulb_2),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(size = 64.dp)
        )
        VerticalSpacer(height = 24.dp)
        Text(
            text = stringResource(id = R.string.anycloud_intro_quick_tile_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        VerticalSpacer(height = 12.dp)
        Text(
            text = stringResource(id = R.string.anycloud_intro_quick_tile_description),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp)
        )
        VerticalSpacer(height = 32.dp)
        AnyCloudIntroQuickTileCard(
            onClick = {
                val statusBarManager = context.getSystemService(
                    StatusBarManager::class.java
                )
                statusBarManager.requestAddTileService(
                    ComponentName(
                        context.packageName,
                        "com.baidaidai.anycloud.service.IntelligentPromptTileService"
                    ),
                    context.getString(
                        R.string.anycloud_intro_quick_tile_label
                    ),
                    AndroidIcon.createWithResource(
                        context,
                        R.drawable.material_symbols_add_a_photo
                    ),
                    context.mainExecutor
                ) { result ->
                    val message = when (result) {
                        StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED,
                        StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED -> null
                        StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> R.string.anycloud_intro_quick_tile_already_added
                        else -> R.string.anycloud_intro_quick_tile_add_failed
                    }
                    if (message != null) {
                        Toast.makeText(
                            context,
                            message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }

}
