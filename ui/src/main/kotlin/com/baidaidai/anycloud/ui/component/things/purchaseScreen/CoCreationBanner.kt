package com.baidaidai.anycloud.ui.component.things.purchaseScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
fun CoCreationBanner(
    modifier: Modifier = Modifier
) {

    val artworkColor = MaterialTheme.colorScheme.onSecondary
    Banner(
        title = stringResource(id = R.string.membership_banner_co_creation_title),
        description = stringResource(id = R.string.membership_banner_co_creation_description),
        badge = stringResource(id = R.string.membership_banner_free),
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = artworkColor
    ) {
        // 三个图案使用同一资源，前后层通过尺寸和透明度区分。
        Icon(
            painter = painterResource(id = R.drawable.material_symbols_person),
            contentDescription = null,
            tint = artworkColor.copy(alpha = 0.2f),
            modifier = Modifier
                .align(alignment = Alignment.Center)
                .offset(x = (-38).dp)
                .size(size = 72.dp)
        )
        Icon(
            painter = painterResource(id = R.drawable.material_symbols_person),
            contentDescription = null,
            tint = artworkColor.copy(alpha = 0.2f),
            modifier = Modifier
                .align(alignment = Alignment.Center)
                .offset(x = 38.dp)
                .size(size = 72.dp)
        )
        Icon(
            painter = painterResource(id = R.drawable.material_symbols_person),
            contentDescription = null,
            tint = artworkColor.copy(alpha = 0.5f),
            modifier = Modifier
                .align(alignment = Alignment.Center)
                .size(size = 104.dp)
        )
    }

}

@PreviewLightDark
@Composable
private fun CoCreationBannerPreview() {

    AnyCloudTheme {
        Box(
            modifier = Modifier
                .background(color = MaterialTheme.colorScheme.surface)
                .padding(all = 16.dp)
        ) {
            CoCreationBanner()
        }
    }

}
