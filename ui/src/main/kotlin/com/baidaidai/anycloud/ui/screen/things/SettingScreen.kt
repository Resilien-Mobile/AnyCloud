package com.baidaidai.anycloud.ui.screen.things

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.IntelligentPromptIntroActivity
import com.baidaidai.anycloud.ui.component.common.VerticalSpacer
import com.baidaidai.anycloud.ui.theme.getListItemColors
import com.baidaidai.anycloud.ui.viewmodel.things.SettingScreenViewModel

@Composable
fun SettingScreen(
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier,
    settingScreenViewModel: SettingScreenViewModel = hiltViewModel()
){
    val isOngoingStyleEnabled by settingScreenViewModel
        .isOngoingStyleEnabled
        .collectAsState()
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(state = rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {

        // Cloud Display Setting
        Text(
            text = stringResource(id = R.string.setting_screen_notifications_section_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 6.dp)
        )
        ListItem(
            leadingContent = {
                Icon(
                    painter = painterResource(R.drawable.material_symbols_compare_arrows),
                    contentDescription = null
                )
            },
            trailingContent = {
                Switch(
                    checked = isOngoingStyleEnabled,
                    onCheckedChange = { isEnabled ->
                        settingScreenViewModel.syncOngoingStyleEnabled(
                            isEnabled = isEnabled
                        )
                    }
                )
            },
            headlineContent = {
                Text(stringResource(R.string.setting_screen_cloud_display_setting_title))
            },
            supportingContent = {
                Text(stringResource(R.string.setting_screen_cloud_display_setting_description))
            },
            colors = getListItemColors(),
            modifier = Modifier.clip(RoundedCornerShape(16.dp))
        )

        VerticalSpacer(height = 12.dp)
        Text(
            text = stringResource(id = R.string.setting_screen_intelligent_section_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 6.dp)
        )
        ListItem(
            leadingContent = {
                Icon(
                    painter = painterResource(id = R.drawable.material_symbols_replay),
                    contentDescription = null
                )
            },
            headlineContent = {
                Text(text = stringResource(id = R.string.setting_screen_replay_intro_title))
            },
            supportingContent = {
                Text(text = stringResource(id = R.string.setting_screen_replay_intro_description))
            },
            colors = getListItemColors(),
            modifier = Modifier
                .clip(shape = RoundedCornerShape(size = 16.dp))
                .clickable {
                    context.startActivity(
                        Intent(
                            context,
                            IntelligentPromptIntroActivity::class.java
                        )
                    )
                }
        )

        VerticalSpacer(height = 12.dp)
        Text(
            text = stringResource(id = R.string.setting_screen_general_section_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 6.dp)
        )
        ListItem(
            leadingContent = {
                Icon(
                    painter = painterResource(id = R.drawable.material_symbols_replay),
                    contentDescription = null
                )
            },
            headlineContent = {
                Text(text = stringResource(id = R.string.setting_screen_replay_app_intro_title))
            },
            supportingContent = {
                Text(text = stringResource(id = R.string.setting_screen_replay_app_intro_description))
            },
            colors = getListItemColors(),
            modifier = Modifier
                .clip(shape = RoundedCornerShape(size = 16.dp))
                .clickable {
                    context.startActivity(
                        Intent().setClassName(
                            context,
                            "com.baidaidai.anycloud.AnyCloudIntroActivity"
                        )
                    )
                }
        )

    }
}
