package com.baidaidai.anycloud.ui.layout.intro

import android.content.Intent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.component.common.VerticalSpacer
import com.baidaidai.anycloud.ui.screen.intro.AnyCloudIntroFeaturesScreen
import com.baidaidai.anycloud.ui.component.intro.AnyCloudIntroHello
import com.baidaidai.anycloud.ui.component.intro.IntroFloatingIcons
import com.baidaidai.anycloud.ui.navigation.intro.AnyCloudIntroFeaturesNavKey
import com.baidaidai.anycloud.ui.navigation.intro.AnyCloudIntroFinishNavKey
import com.baidaidai.anycloud.ui.navigation.intro.AnyCloudIntroPermissionsNavKey
import com.baidaidai.anycloud.ui.navigation.intro.AnyCloudIntroQuickTileNavKey
import com.baidaidai.anycloud.ui.navigation.intro.AnyCloudIntroWelcomeNavKey
import com.baidaidai.anycloud.ui.screen.intro.AnyCloudIntroWelcomeScreen
import com.baidaidai.anycloud.ui.screen.intro.AnyCloudIntroPermissionsScreen
import com.baidaidai.anycloud.ui.screen.intro.AnyCloudIntroQuickTileScreen
import com.baidaidai.anycloud.ui.viewmodel.intro.IntroPermissionsScreenViewModel

@Composable
fun AnyCloudIntroLayout(
    onExit: () -> Unit,
) {

    // vm
    val introPermissionScreenViewModel: IntroPermissionsScreenViewModel = hiltViewModel()

    val introPermissionScreenUiState by introPermissionScreenViewModel.uiState.collectAsState()

    val context = LocalContext.current

    val backStack = rememberNavBackStack(AnyCloudIntroWelcomeNavKey)
    val currentPage = backStack.last()

    var cloudCenter by remember { mutableStateOf(Offset.Unspecified) }
    var cloudBounds by remember { mutableStateOf(Rect.Zero) }
    var backgroundOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background)
            .onGloballyPositioned { coordinates ->
                backgroundOffset = coordinates.positionInRoot()
            }  // 用于校准全屏效果中心
    ) {
        if (currentPage == AnyCloudIntroWelcomeNavKey && cloudCenter.isSpecified && cloudBounds.width > 0f) {
            IntroFloatingIcons(
                origin = cloudCenter - backgroundOffset,
                cloudBounds = cloudBounds.translate(-backgroundOffset),
                modifier = Modifier.fillMaxSize()
            )
        }  // 为了全屏效果的折中妥协方案
        Scaffold(
            containerColor = if (currentPage == AnyCloudIntroWelcomeNavKey) Color.Transparent else MaterialTheme.colorScheme.background,  // 为了全屏效果的折中妥协方案
            topBar = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(height = 48.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 608.dp)
                            .fillMaxWidth()
                    ) {
                        if (currentPage != AnyCloudIntroWelcomeNavKey) {
                            IconButton(
                                onClick = { backStack.removeLastOrNull() },
                                modifier = Modifier.padding(start = 16.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.material_symbols_arrow_back),
                                    contentDescription = stringResource(id = R.string.intelligent_prompt_intro_back)
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(height = 174.dp)  // 核心防抖，固定容积
                ) {
                    if (currentPage == AnyCloudIntroWelcomeNavKey) {
                        FilledIconButton(
                            onClick = {
                                backStack.add(element = AnyCloudIntroFeaturesNavKey)
                            },
                            modifier = Modifier
                                .padding(
                                    top = 16.dp,
                                    bottom = 88.dp
                                )
                                .size(size = 70.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.material_symbols_arrow_back),
                                contentDescription = stringResource(id = R.string.intelligent_prompt_intro_next),
                                modifier = Modifier
                                    .size(size = 28.dp)
                                    .rotate(degrees = 180f)
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                when (currentPage) {
                                    AnyCloudIntroFeaturesNavKey -> backStack.add(element = AnyCloudIntroPermissionsNavKey)
                                    AnyCloudIntroPermissionsNavKey -> backStack.add(
                                        element = if (introPermissionScreenUiState.isScreenshotAccessibilityEnabled) {
                                            AnyCloudIntroQuickTileNavKey
                                        } else {
                                            AnyCloudIntroFinishNavKey
                                        }
                                    )
                                    AnyCloudIntroQuickTileNavKey -> backStack.add(element = AnyCloudIntroFinishNavKey)
                                    AnyCloudIntroFinishNavKey -> {
                                        introPermissionScreenViewModel.completeIntro()
                                        context.startActivity(
                                            Intent().setClassName(
                                                context,
                                                "com.baidaidai.anycloud.MainActivity"
                                            ).addFlags(
                                                Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                            )
                                        )

                                        onExit()
                                    }
                                }
                            },
                            enabled = currentPage == AnyCloudIntroFeaturesNavKey || introPermissionScreenUiState.areNotificationsEnabled,
                            modifier = Modifier
                                .widthIn(max = 608.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 16.dp)
                                .heightIn(min = 56.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    id = if (currentPage == AnyCloudIntroFinishNavKey) R.string.anycloud_intro_enter else R.string.intelligent_prompt_intro_next
                                )
                            )
                        }
                    }
                }
            }
        ) { contentPadding ->
            SharedTransitionLayout(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
            ) {
                NavDisplay(
                    backStack = backStack,
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = {
                        (slideInHorizontally { width -> width } + fadeIn()) togetherWith
                            (slideOutHorizontally { width -> -width } + fadeOut())
                    },
                    popTransitionSpec = {
                        (slideInHorizontally { width -> -width } + fadeIn()) togetherWith
                            (slideOutHorizontally { width -> width } + fadeOut())
                    },
                    predictivePopTransitionSpec = {
                        (slideInHorizontally { width -> -width } + fadeIn()) togetherWith
                            (slideOutHorizontally { width -> width } + fadeOut())
                    },
                    entryProvider = entryProvider {
                        entry<AnyCloudIntroWelcomeNavKey> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                val cloudModifier = Modifier.sharedElement(
                                    sharedContentState = rememberSharedContentState(key = "intro cloud"),
                                    animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                )
                                AnyCloudIntroWelcomeScreen(
                                    modifier = Modifier.widthIn(max = 608.dp).fillMaxSize(),
                                    cloudModifier = cloudModifier,
                                    onCloudCenterChanged = { center -> cloudCenter = center },
                                    onCloudBoundsChanged = { bounds -> cloudBounds = bounds }
                                )
                            }
                        }
                        entry<AnyCloudIntroFeaturesNavKey> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                val cloudModifier = Modifier.sharedElement(
                                    sharedContentState = rememberSharedContentState(key = "intro cloud"),
                                    animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                )
                                AnyCloudIntroFeaturesScreen(
                                    modifier = Modifier.widthIn(max = 608.dp).fillMaxSize(),
                                    cloudModifier = cloudModifier
                                )
                            }
                        }
                        entry<AnyCloudIntroPermissionsNavKey> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                val cloudModifier = Modifier.sharedElement(
                                    sharedContentState = rememberSharedContentState(key = "intro cloud"),
                                    animatedVisibilityScope = LocalNavAnimatedContentScope.current
                                )
                                AnyCloudIntroPermissionsScreen(
                                    modifier = Modifier
                                        .widthIn(max = 608.dp)
                                        .fillMaxSize(),
                                    cloudModifier = cloudModifier
                                )
                            }
                        }
                        entry<AnyCloudIntroQuickTileNavKey> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                AnyCloudIntroQuickTileScreen(
                                    modifier = Modifier
                                        .widthIn(max = 608.dp)
                                        .fillMaxSize()
                                )
                            }
                        }
                        entry<AnyCloudIntroFinishNavKey> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = 608.dp)
                                        .fillMaxSize()
                                        .verticalScroll(state = rememberScrollState())
                                        .padding(horizontal = 24.dp, vertical = 32.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    AnyCloudIntroHello()
                                    VerticalSpacer(height = 32.dp)
                                    Text(
                                        text = stringResource(id = R.string.anycloud_intro_welcome_title),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }
    }

}

