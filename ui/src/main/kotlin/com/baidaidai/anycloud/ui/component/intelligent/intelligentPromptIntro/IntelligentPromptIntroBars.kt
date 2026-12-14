package com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptIntro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme

@Composable
fun IntelligentPromptIntroTopBar(
    stepText: String,
    enabled: Boolean,
    onBack: () -> Unit
) {

    Box(
        modifier = Modifier.fillMaxWidth().statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.widthIn(max = 608.dp).fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                enabled = enabled
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.material_symbols_arrow_back),
                    contentDescription = stringResource(id = R.string.intelligent_prompt_intro_back)
                )
            }
            Text(
                text = stepText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 12.dp)
            )
        }
    }

}

@Composable
fun IntelligentPromptIntroBottomBar(
    buttonText: String,
    enabled: Boolean,
    onClick: () -> Unit
) {

    Box(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.widthIn(max = 608.dp).fillMaxWidth()
                .padding(
                    horizontal = 24.dp,
                    vertical = 16.dp
                ).heightIn(min = 56.dp)
        ) {
            Text(text = buttonText)
        }
    }

}

@PreviewLightDark
@Composable
private fun IntelligentPromptIntroTopBarPreview() {
    AnyCloudTheme {
        IntelligentPromptIntroTopBar(
            stepText = "1 / 3",
            enabled = true,
            onBack = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun IntelligentPromptIntroBottomBarPreview() {
    AnyCloudTheme {
        IntelligentPromptIntroBottomBar(
            buttonText = "Next",
            enabled = true,
            onClick = {}
        )
    }
}
