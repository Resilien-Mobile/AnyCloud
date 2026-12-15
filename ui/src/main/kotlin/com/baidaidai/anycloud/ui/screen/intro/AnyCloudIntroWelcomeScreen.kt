package com.baidaidai.anycloud.ui.screen.intro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.component.common.VerticalSpacer
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme

@Composable
fun AnyCloudIntroWelcomeScreen(
    modifier: Modifier = Modifier,
    cloudModifier: Modifier = Modifier,
    onCloudCenterChanged: (Offset) -> Unit = {},
    onCloudBoundsChanged: (Rect) -> Unit = {}
) {

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(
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
                modifier = cloudModifier
                    .size(size = 112.dp)
                    .onGloballyPositioned { coordinates ->
                        val topLeft = coordinates.positionInRoot()
                        val center = topLeft + Offset(
                            x = coordinates.size.width / 2f,
                            y = coordinates.size.height / 2f
                        )
                        onCloudCenterChanged(center)
                        onCloudBoundsChanged(coordinates.boundsInRoot())
                    }
            )
            VerticalSpacer(height = 32.dp)
            Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }

}

@PreviewLightDark
@Composable
private fun AnyCloudIntroWelcomeScreenPreview() {

    AnyCloudTheme {
        AnyCloudIntroWelcomeScreen(modifier = Modifier.fillMaxSize())
    }

}
