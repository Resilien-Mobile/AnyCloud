package com.baidaidai.anycloud.ui.screen.intro

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.component.common.VerticalSpacer
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme
import com.baidaidai.anycloud.ui.theme.getExpressiveListItemShape
import com.baidaidai.anycloud.ui.theme.getListItemColors

private data class IntroFeature(
    @DrawableRes val icon: Int,
    @StringRes val title: Int,
    @StringRes val description: Int
)

@Composable
fun AnyCloudIntroFeaturesScreen(
    modifier: Modifier = Modifier,
    cloudModifier: Modifier = Modifier
) {

    val features = listOf(
        IntroFeature(
            icon = R.drawable.material_symbols_task,
            title = R.string.anycloud_intro_schedule_title,
            description = R.string.anycloud_intro_schedule_description
        ),
        IntroFeature(
            icon = R.drawable.material_symbols_cloud,
            title = R.string.anycloud_intro_reminders_title,
            description = R.string.anycloud_intro_reminders_description
        ),
        IntroFeature(
            icon = R.drawable.material_symbols_neurology,
            title = R.string.anycloud_intro_intelligent_title,
            description = R.string.anycloud_intro_intelligent_description
        ),
        IntroFeature(
            icon = R.drawable.material_symbols_assistant_navigation,
            title = R.string.anycloud_intro_clipboard_title,
            description = R.string.anycloud_intro_clipboard_description
        ),
        IntroFeature(
            icon = R.drawable.material_symbols_info_i,
            title = R.string.anycloud_intro_more_title,
            description = R.string.anycloud_intro_more_description
        )
    )

    Column(
        modifier = modifier
            .verticalScroll(state = rememberScrollState())
            .padding(
                horizontal = 24.dp,
                vertical = 32.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.material_symbols_cloud),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = cloudModifier.size(size = 64.dp)
        )
        VerticalSpacer(height = 24.dp)
        Text(
            text = stringResource(id = R.string.anycloud_intro_features_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        VerticalSpacer(height = 24.dp)
        features.forEachIndexed { index, feature ->
            ListItem(
                headlineContent = { Text(text = stringResource(id = feature.title)) },
                supportingContent = { Text(text = stringResource(id = feature.description)) },
                leadingContent = {
                    Icon(
                        painter = painterResource(id = feature.icon),
                        contentDescription = null
                    )
                },
                colors = getListItemColors(),
                modifier = Modifier.clip(
                    shape = getExpressiveListItemShape(
                        index = index,
                        list = features
                    )
                )
            )
            if (index < features.lastIndex) {
                VerticalSpacer(height = 2.dp)
            }
        }
    }

}

@PreviewLightDark
@Composable
private fun AnyCloudIntroFeaturesScreenPreview() {

    AnyCloudTheme { AnyCloudIntroFeaturesScreen() }

}
