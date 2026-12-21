package com.baidaidai.anycloud.ui.component.things.purchaseScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme

@Composable
fun EverlastingBanner(
    modifier: Modifier = Modifier
) {

    val artworkColor = MaterialTheme.colorScheme.onPrimary
    Banner(
        title = stringResource(id = R.string.membership_banner_everlasting_title),
        description = stringResource(id = R.string.membership_banner_everlasting_description),
        badge = stringResource(id = R.string.membership_banner_monthly),
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = artworkColor
    ) {
        Image(
            painter = painterResource(id = R.drawable.membership_banner_spirits),
            contentDescription = null,
            modifier = Modifier
                .align(alignment = Alignment.Center)
                .fillMaxWidth()
                .fillMaxHeight(fraction = 0.9f),
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(color = artworkColor.copy(alpha = 0.8f))
        )
    }

}

@PreviewLightDark
@Composable
private fun EverlastingBannerPreview() {

    AnyCloudTheme {
        Box(
            modifier = Modifier
                .background(color = MaterialTheme.colorScheme.surface)
                .padding(all = 16.dp)
        ) {
            EverlastingBanner()
        }
    }

}
