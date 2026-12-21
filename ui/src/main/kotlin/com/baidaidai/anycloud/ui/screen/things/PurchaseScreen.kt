package com.baidaidai.anycloud.ui.screen.things

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.component.common.VerticalSpacer
import com.baidaidai.anycloud.ui.component.things.purchaseScreen.CoCreationBanner
import com.baidaidai.anycloud.ui.component.things.purchaseScreen.EverlastingBanner
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme

private enum class MembershipBannerLevel {
    CO_CREATION,
    EVERLASTING
}

@Composable
fun PurchaseScreen(
    contentPadding: PaddingValues,
    onPurchaseClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    // 双页不循环，默认停在共创者。
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { 2 }
    )
    val selectedLevel = if (pagerState.currentPage == 0) {
        MembershipBannerLevel.CO_CREATION
    } else {
        MembershipBannerLevel.EVERLASTING
    }
    val pageDescription = stringResource(
        id = R.string.purchase_screen_page_description,
        formatArgs = arrayOf(
            pagerState.currentPage + 1,
            pagerState.pageCount
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(paddingValues = contentPadding)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(weight = 1f)
                .fillMaxWidth()
        ) { page ->
            val level = if (page == 0) {
                MembershipBannerLevel.CO_CREATION
            } else {
                MembershipBannerLevel.EVERLASTING
            }
            PurchaseLevelContent(
                level = level,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 页码和操作固定在底部，不遮挡可滚动的权益。
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.semantics {
                    stateDescription = pageDescription
                },
                horizontalArrangement = Arrangement.spacedBy(space = 8.dp)
            ) {
                repeat(times = pagerState.pageCount) { index ->
                    Spacer(
                        modifier = Modifier
                            .size(size = 8.dp)
                            .background(
                                color = if (pagerState.currentPage == index) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                                shape = CircleShape
                            )
                    )
                }
            }
            VerticalSpacer(height = 20.dp)
            Button(
                onClick = onPurchaseClick,
                enabled = selectedLevel == MembershipBannerLevel.EVERLASTING,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height = 56.dp)
            ) {
                Text(
                    text = stringResource(
                        id = if (selectedLevel == MembershipBannerLevel.CO_CREATION) {
                            R.string.purchase_screen_current_level
                        } else {
                            R.string.purchase_screen_monthly_price
                        }
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

}

@Composable
private fun PurchaseLevelContent(
    level: MembershipBannerLevel,
    modifier: Modifier = Modifier
) {

    val benefitList = when (level) {
        MembershipBannerLevel.CO_CREATION -> listOf(
            stringResource(id = R.string.purchase_screen_co_creation_api),
            stringResource(id = R.string.purchase_screen_co_creation_model),
            stringResource(id = R.string.purchase_screen_co_creation_features),
            stringResource(id = R.string.purchase_screen_co_creation_quota)
        )
        MembershipBannerLevel.EVERLASTING -> listOf(
            stringResource(id = R.string.purchase_screen_everlasting_api),
            stringResource(id = R.string.purchase_screen_everlasting_model),
            stringResource(id = R.string.purchase_screen_everlasting_features),
            stringResource(id = R.string.purchase_screen_everlasting_policies)
        )
    }

    Column(
        modifier = modifier
            .verticalScroll(state = rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        when (level) {
            MembershipBannerLevel.CO_CREATION -> CoCreationBanner()
            MembershipBannerLevel.EVERLASTING -> EverlastingBanner()
        }
        VerticalSpacer(height = 24.dp)
        Text(
            text = stringResource(id = R.string.purchase_screen_benefits),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        VerticalSpacer(height = 12.dp)
        benefitList.forEach { benefit ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(space = 10.dp)
            ) {
                Text(
                    text = "\u00B7",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 24.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = benefit,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

}

@PreviewLightDark
@Composable
private fun PurchaseScreenPreview() {

    AnyCloudTheme {
        PurchaseScreen(
            contentPadding = PaddingValues(all = 0.dp),
            onPurchaseClick = {}
        )
    }

}
