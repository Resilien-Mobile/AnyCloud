package com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptIntro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.baidaidai.anycloud.domain.intelligentlife.error.IntelligentLifeError
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.component.common.ExpressiveDialog
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme

@Composable
fun IntelligentPromptIntroErrorDialog(
    error: IntelligentLifeError,
    onDismiss: () -> Unit
) {

    ExpressiveDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = error.errorMessage) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.intelligent_prompt_intro_ok))
            }
        },
        content = {
            Column(
                modifier = Modifier.heightIn(max = 300.dp).verticalScroll(state = rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(space = 12.dp)
            ) {
                error.errorCompanion?.let { companion ->
                    Text(text = companion)
                }
                Text(
                    text = error.errorCause,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )

}

@PreviewLightDark
@Composable
private fun IntelligentPromptIntroErrorDialogPreview() {

    AnyCloudTheme {
        IntelligentPromptIntroErrorDialog(
            error = IntelligentLifeError(
                errorMessage = "Model import failed",
                errorCause = "Unable to read the model file.",
                errorCompanion = "Please select a LiteRT-LM model."
            ),
            onDismiss = {}
        )
    }

}
