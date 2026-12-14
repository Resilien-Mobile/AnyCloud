package com.baidaidai.anycloud.ui.layout.intelligent

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptIntro.IntelligentPromptIntroBottomBar
import com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptIntro.IntelligentPromptIntroErrorDialog
import com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptIntro.IntelligentPromptIntroModelPage
import com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptIntro.IntelligentPromptIntroSummaryPage
import com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptIntro.IntelligentPromptIntroTopBar
import com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptIntro.IntelligentPromptIntroWelcomePage
import com.baidaidai.anycloud.ui.viewmodel.intelligent.IntelligentPromptIntroViewModel
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@Serializable
private data object IntroWelcomeKey : NavKey

@Serializable
private data object IntroModelKey : NavKey

@Serializable
private data object IntroSummaryKey : NavKey

@Composable
fun IntelligentPromptIntroLayout(
    onFinish: () -> Unit,
    viewModel: IntelligentPromptIntroViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsState()
    val error by viewModel.error.collectAsState(initial = null)
    val backStack = rememberNavBackStack(IntroWelcomeKey)
    val currentPage = backStack.last()
    var modelSelectionCountdown by remember { mutableIntStateOf(3) }
    val modelPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importModel(modelUri = uri.toString())
    }

    fun navigateBack() {

        if (uiState.isImporting) return
        if (backStack.size > 1) backStack.removeLastOrNull() else onFinish()

    }

    BackHandler { navigateBack() }

    LaunchedEffect(currentPage) {
        if (currentPage == IntroModelKey) {
            modelSelectionCountdown = 3
            while (modelSelectionCountdown > 0) {
                delay(timeMillis = 1000L)
                modelSelectionCountdown -= 1
            }
        }
    }
    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) onFinish()
    }

    error?.let { error ->
        IntelligentPromptIntroErrorDialog(
            error = error,
            onDismiss = viewModel::dismissError
        )
    }

    val buttonText = when {
        currentPage == IntroSummaryKey -> stringResource(id = R.string.intelligent_prompt_intro_finish)
        currentPage != IntroModelKey -> stringResource(id = R.string.intelligent_prompt_intro_next)
        modelSelectionCountdown > 0 -> stringResource(id = R.string.intelligent_prompt_intro_countdown, modelSelectionCountdown)
        uiState.isImporting -> stringResource(id = R.string.intelligent_prompt_intro_importing_button)
        uiState.isModelReady -> stringResource(id = R.string.intelligent_prompt_intro_next)
        uiState.isModelImportFailed -> stringResource(id = R.string.intelligent_prompt_intro_reselect_model)
        else -> stringResource(id = R.string.intelligent_prompt_intro_choose_model)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(
            left = 0,
            top = 0,
            right = 0,
            bottom = 0
        ),
        topBar = {
            IntelligentPromptIntroTopBar(
                stepText = when (currentPage) {
                    IntroWelcomeKey -> stringResource(id = R.string.intelligent_prompt_intro_step, 1, 3)
                    IntroModelKey -> stringResource(id = R.string.intelligent_prompt_intro_step, 2, 3)
                    else -> stringResource(id = R.string.intelligent_prompt_intro_step, 3, 3)
                },
                enabled = !uiState.isImporting,
                onBack = ::navigateBack
            )
        },
        bottomBar = {
            IntelligentPromptIntroBottomBar(
                buttonText = buttonText,
                enabled = !uiState.isImporting && (currentPage != IntroModelKey || modelSelectionCountdown == 0),
                onClick = {
                    when (currentPage) {
                        IntroWelcomeKey -> backStack.add(element = IntroModelKey)
                        IntroModelKey -> if (uiState.isModelReady) {
                            backStack.add(element = IntroSummaryKey)
                        } else {
                            modelPicker.launch(arrayOf("*/*"))
                        }
                        IntroSummaryKey -> viewModel.completeSetup()
                    }
                }
            )
        }
    ) { contentPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(paddingValues = contentPadding),
            contentAlignment = Alignment.Center
        ) {
            NavDisplay(
                backStack = backStack,
                onBack = ::navigateBack,
                modifier = Modifier.widthIn(max = 608.dp).fillMaxSize(),
                transitionSpec = { introForwardTransition() },
                popTransitionSpec = { introBackTransition() },
                predictivePopTransitionSpec = { introBackTransition() },
                entryProvider = entryProvider {
                    entry<IntroWelcomeKey> { IntelligentPromptIntroWelcomePage() }
                    entry<IntroModelKey> {
                        IntelligentPromptIntroModelPage(
                            isImporting = uiState.isImporting,
                            isModelReady = uiState.isModelReady,
                            isModelImportFailed = uiState.isModelImportFailed
                        )
                    }
                    entry<IntroSummaryKey> { IntelligentPromptIntroSummaryPage() }
                }
            )
        }
    }

}

private fun introForwardTransition(): ContentTransform {

    return (slideInHorizontally(animationSpec = tween(durationMillis = 300)) { fullWidth -> fullWidth / 5 } +
        fadeIn(animationSpec = tween(durationMillis = 300))) togetherWith
        (slideOutHorizontally(animationSpec = tween(durationMillis = 300)) { fullWidth -> -fullWidth / 8 } +
            fadeOut(animationSpec = tween(durationMillis = 220)))

}

private fun introBackTransition(): ContentTransform {

    return (slideInHorizontally(animationSpec = tween(durationMillis = 300)) { fullWidth -> -fullWidth / 5 } +
        fadeIn(animationSpec = tween(durationMillis = 300))) togetherWith
        (slideOutHorizontally(animationSpec = tween(durationMillis = 300)) { fullWidth -> fullWidth / 8 } +
            fadeOut(animationSpec = tween(durationMillis = 220)))

}
