package com.baidaidai.anycloud.ui.screen.intelligent

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptScreen.PromptListItem
import com.baidaidai.anycloud.ui.R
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

    val intelligentPromptList by intelligentPromptScreenViewModel.intelligentPromptList.collectAsState()
    var selectedType by rememberSaveable { mutableStateOf<LifeStyle?>(null) }

    val filteredPrompts = intelligentPromptList
        .filter { intelligentPrompt ->
            when (selectedType) {
                LifeStyle.MOVIE -> intelligentPrompt is MoviePrompt
                LifeStyle.TRAIN -> intelligentPrompt is TrainPrompt
                LifeStyle.PLANE -> intelligentPrompt is PlanePrompt
                LifeStyle.MEETING -> intelligentPrompt is MeetingPrompt
                LifeStyle.DRINK -> intelligentPrompt is DrinkPrompt
                LifeStyle.PARCEL -> intelligentPrompt is ParcelPrompt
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
            Text(
                text = "No results",
                modifier = Modifier.padding(innerPadding).padding(16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                itemsIndexed(items = filteredPrompts) { index, prompt ->
                    PromptListItem(
                        prompt = prompt,
                        modifier = Modifier.clip(
                            shape = getExpressiveListItemShape(
                                index = index,
                                list = filteredPrompts
                            )
                        )
                    )
                }
            }
        }

    }

}

