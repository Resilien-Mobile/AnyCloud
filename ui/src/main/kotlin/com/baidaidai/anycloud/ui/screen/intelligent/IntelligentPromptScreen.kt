package com.baidaidai.anycloud.ui.screen.intelligent

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.LifeStyle
import com.baidaidai.anycloud.domain.intelligentlife.model.MeetingPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.MoviePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.PlanePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.TrainPrompt
import com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptScreen.IntelligentPromptFilterBar
import com.baidaidai.anycloud.ui.component.common.EmptyState
import com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptScreen.PromptListItem
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.IntelligentPromptIntroActivity
import com.baidaidai.anycloud.ui.theme.getExpressiveListItemShape
import com.baidaidai.anycloud.ui.theme.getTopAppBarIconButtonColors
import com.baidaidai.anycloud.ui.viewmodel.intelligent.IntelligentPromptScreenViewModel

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun IntelligentPromptScreen(
    modifier: Modifier = Modifier,
    intelligentPromptScreenViewModel: IntelligentPromptScreenViewModel = hiltViewModel(),
    onNavigationButtonClick: () -> Unit = {}
) {

    // State
    val intelligentPromptList by intelligentPromptScreenViewModel.intelligentPromptList.collectAsState()
    var selectedType by rememberSaveable { mutableStateOf<LifeStyle?>(null) }

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        val isSetupCompleted = intelligentPromptScreenViewModel.getIntelligentPromptSetupCompleted()
        if (!isSetupCompleted) {
            context.startActivity(
                Intent(
                    context,
                    IntelligentPromptIntroActivity::class.java
                )
            )
        }
    }

    val filteredPrompts = intelligentPromptList
        .filter { record ->
            when (selectedType) {
                LifeStyle.MOVIE -> record.prompt is MoviePrompt
                LifeStyle.TRAIN -> record.prompt is TrainPrompt
                LifeStyle.PLANE -> record.prompt is PlanePrompt
                LifeStyle.MEETING -> record.prompt is MeetingPrompt
                LifeStyle.DRINK -> record.prompt is DrinkPrompt
                LifeStyle.PARCEL -> record.prompt is ParcelPrompt
                null -> true
            }
        }

    Scaffold(
        modifier = modifier,
        topBar = {
            Column {
                LargeFlexibleTopAppBar(
                    title = { Text(text = "Intelligent Prompt", style = MaterialTheme.typography.displaySmall) },
                    navigationIcon = {
                        IconButton(
                            onClick = onNavigationButtonClick,
                            colors = getTopAppBarIconButtonColors()
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.material_symbols_menu),
                                contentDescription = stringResource(R.string.clipboard_pilot_screen_top_app_bar_menu_content_description)
                            )
                        }
                    }
                )
                IntelligentPromptFilterBar(
                    selectedType = selectedType,
                    onSelectedTypeChange = { selectedType = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    ) { innerPadding ->

        if (filteredPrompts.isEmpty()) {
            EmptyState(
                prompt = stringResource(id = R.string.intelligent_prompt_no_results),
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                    ),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(
                    items = filteredPrompts,
                    key = { _, record -> record.id }
                ) { index, record ->
                    val shape = getExpressiveListItemShape(
                        index = index,
                        list = filteredPrompts
                    )
                    val dismissState = rememberSwipeToDismissBoxState()

                    SwipeToDismissBox(
                        state = dismissState,
                        modifier = Modifier.clip(shape = shape),
                        enableDismissFromStartToEnd = false,
                        onDismiss = { value ->
                            if (value == SwipeToDismissBoxValue.EndToStart) {
                                intelligentPromptScreenViewModel.deleteIntelligentPrompt(
                                    record = record
                                )
                            }
                        },
                        backgroundContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(color = MaterialTheme.colorScheme.errorContainer)
                                    .padding(end = 24.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.material_symbols_delete),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    ) {
                        PromptListItem(
                            prompt = record.prompt
                        )
                    }
                }
            }
        }

    }

}

