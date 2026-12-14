package com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptIntro

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.component.common.VerticalSpacer
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun IntelligentPromptIntroModelPage(
    isImporting: Boolean,
    isModelReady: Boolean,
    isModelImportFailed: Boolean
) {

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(state = rememberScrollState())
            .padding(
                horizontal = 24.dp,
                vertical = 32.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isImporting) {
            ContainedLoadingIndicator(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                indicatorColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(size = 112.dp)
            )
        } else {
            Box(
                modifier = Modifier.size(size = 112.dp).background(
                    color = if (isModelImportFailed) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(
                        id = when {
                            isModelImportFailed -> R.drawable.material_symbols_close
                            isModelReady -> R.drawable.material_symbols_check
                            else -> R.drawable.material_symbols_folder_open
                        }
                    ),
                    contentDescription = null,
                    tint = if (isModelImportFailed) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(size = if (isModelReady || isModelImportFailed) 56.dp else 48.dp)
                )
            }
        }
        VerticalSpacer(height = 32.dp)
        Text(
            text = stringResource(
                id = when {
                    isImporting -> R.string.intelligent_prompt_intro_importing_title
                    isModelImportFailed -> R.string.intelligent_prompt_intro_import_failed
                    isModelReady -> R.string.intelligent_prompt_intro_model_ready_title
                    else -> R.string.intelligent_prompt_intro_model_title
                }
            ),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        VerticalSpacer(height = 16.dp)
        Text(
            text = stringResource(
                id = when {
                    isImporting -> R.string.intelligent_prompt_intro_importing_description
                    isModelImportFailed -> R.string.intelligent_prompt_intro_model_failed_description
                    isModelReady -> R.string.intelligent_prompt_intro_model_ready_description
                    else -> R.string.intelligent_prompt_intro_model_description
                }
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }

}

@PreviewLightDark
@Composable
private fun ModelWaitingPreview() {
    AnyCloudTheme {
        IntelligentPromptIntroModelPage(
            isImporting = false,
            isModelReady = false,
            isModelImportFailed = false
        )
    }
}

@PreviewLightDark
@Composable
private fun ModelImportingPreview() {
    AnyCloudTheme {
        IntelligentPromptIntroModelPage(
            isImporting = true,
            isModelReady = false,
            isModelImportFailed = false
        )
    }
}

@PreviewLightDark
@Composable
private fun ModelReadyPreview() {
    AnyCloudTheme {
        IntelligentPromptIntroModelPage(
            isImporting = false,
            isModelReady = true,
            isModelImportFailed = false
        )
    }
}

@PreviewLightDark
@Composable
private fun ModelFailedPreview() {
    AnyCloudTheme {
        IntelligentPromptIntroModelPage(
            isImporting = false,
            isModelReady = false,
            isModelImportFailed = true
        )
    }
}
