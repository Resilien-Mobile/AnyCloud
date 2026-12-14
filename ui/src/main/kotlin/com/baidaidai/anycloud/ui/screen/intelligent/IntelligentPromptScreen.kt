package com.baidaidai.anycloud.ui.screen.intelligent

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkBrand
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkCategory
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IllegalPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.LifeStyle
import com.baidaidai.anycloud.domain.intelligentlife.model.MeetingPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.MoviePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelNumber
import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.PlanePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.TrainPrompt
import com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptScreen.IntelligentPromptFilterBar
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme
import com.baidaidai.anycloud.ui.theme.getTopAppBarIconButtonColors
import com.baidaidai.anycloud.ui.viewmodel.intelligent.IntelligentPromptScreenViewModel

@Composable
fun IntelligentPromptScreen(
    modifier: Modifier = Modifier,
    intelligentPromptScreenViewModel: IntelligentPromptScreenViewModel = hiltViewModel(),
    onNavigationButtonClick: () -> Unit = {}
) {

    val intelligentPromptList by intelligentPromptScreenViewModel.intelligentPromptList.collectAsState()
    var selectedType by rememberSaveable { mutableStateOf<LifeStyle?>(null) }

    IntelligentPromptScreenContent(
        intelligentPromptList = intelligentPromptList,
        selectedType = selectedType,
        onSelectedTypeChange = { selectedType = it },
        modifier = modifier,
        onNavigationButtonClick = onNavigationButtonClick
    )

}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun IntelligentPromptScreenContent(
    intelligentPromptList: List<IntelligentPrompt>,
    selectedType: LifeStyle?,
    onSelectedTypeChange: (LifeStyle?) -> Unit,
    modifier: Modifier = Modifier,
    onNavigationButtonClick: () -> Unit = {}
) {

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
                    onSelectedTypeChange = onSelectedTypeChange,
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
                    val shape = when {
                        filteredPrompts.size == 1 -> RoundedCornerShape(16.dp)
                        index == 0 -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                        index == filteredPrompts.lastIndex -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
                        else -> RoundedCornerShape(4.dp)
                    }
                    PromptListItem(
                        prompt = prompt,
                        modifier = Modifier.clip(shape)
                    )
                }
            }
        }

    }

}

/**
 * 未审
 */
@Composable
private fun PromptListItem(
    prompt: IntelligentPrompt,
    modifier: Modifier = Modifier
) {

    val title = when (prompt) {
        is MoviePrompt -> "Movie"
        is TrainPrompt -> "Train"
        is PlanePrompt -> "Plane"
        is MeetingPrompt -> "Meeting"
        is DrinkPrompt -> "Drink"
        is ParcelPrompt -> "Parcel"
        IllegalPrompt -> "Unrecognized"
    }
    val fields = when (prompt) {
        is MoviePrompt -> listOfNotNull(prompt.cinemaName, prompt.seats?.joinToString(), prompt.showTime)
        is TrainPrompt -> listOfNotNull(prompt.trainNumber, prompt.seatAndTime)
        is PlanePrompt -> listOfNotNull(prompt.airline, prompt.flightNumber, prompt.seatAndTime)
        is MeetingPrompt -> listOfNotNull(prompt.meetingName, prompt.meetingCode, prompt.agendaAndTime)
        is DrinkPrompt -> listOfNotNull(prompt.brand.displayLabel, prompt.pickupCode, prompt.content)
        is ParcelPrompt -> listOfNotNull(
            prompt.brand,
            prompt.stage,
            when (val number = prompt.number) {
                is ParcelNumber.PickupCode -> number.raw
                is ParcelNumber.TrackingNo -> number.raw
                null -> null
            }
        )
        IllegalPrompt -> emptyList()
    }.filter { it.isNotBlank() }
    val headline = fields.firstOrNull() ?: title
    val details = fields.drop(1).joinToString(" · ")
    val icon = when (prompt) {
        is MoviePrompt -> R.drawable.material_symbols_ticket
        is DrinkPrompt -> R.drawable.material_symbols_fastfood
        is ParcelPrompt -> R.drawable.material_symbols_box
        is TrainPrompt -> R.drawable.material_symbols_train
        is PlanePrompt -> R.drawable.material_symbols_flight_takeoff
        is MeetingPrompt -> R.drawable.material_symbols_person_raised_hand
        IllegalPrompt -> R.drawable.material_symbols_error
    }

    ListItem(
        modifier = modifier.fillMaxWidth(),
        leadingContent = {
            Icon(
                painter = painterResource(icon),
                contentDescription = null
            )
        },
        overlineContent = { Text(text = title) },
        headlineContent = { Text(text = headline) },
        supportingContent = if (details.isNotEmpty()) {
            { Text(text = details) }
        } else {
            null
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            leadingContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            overlineContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            supportingContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )

}

@PreviewLightDark
@Composable
private fun PreviewIntelligentPromptScreen() {

    var selectedType by rememberSaveable { mutableStateOf<LifeStyle?>(null) }
    val sampleIntelligentPromptList: List<IntelligentPrompt> = listOf(
        MoviePrompt(cinemaName = "万达影城", seats = listOf("5排9座", "5排10座"), showTime = "19:30"),
        TrainPrompt(trainNumber = "G1234", seatAndTime = "明天 08:30 · 05车12A"),
        DrinkPrompt(brand = DrinkBrand.Generic(DrinkCategory.COFFEE), pickupCode = "A123", content = "冰美式 · 少冰"),
        ParcelPrompt(brand = "顺丰", stage = "菜鸟驿站", number = ParcelNumber.PickupCode("5-10-1011")),
        MeetingPrompt(meetingName = "产品周会", meetingCode = "123 456 789", agendaAndTime = "今天 14:00"),
        PlanePrompt(airline = "中国国航", flightNumber = "CA1234", seatAndTime = "周五 16:20 · 18A"),
        MoviePrompt(cinemaName = "百丽宫影城", seats = listOf("8排6座"), showTime = "周六 20:15"),
        TrainPrompt(trainNumber = "D5682", seatAndTime = "周日 18:45 · 03车08C"),
        DrinkPrompt(brand = DrinkBrand.Generic(DrinkCategory.MILK_TEA), pickupCode = "B028", content = "茉莉奶茶 · 三分糖"),
        ParcelPrompt(brand = "圆通", stage = "小区快递柜", number = ParcelNumber.PickupCode("3-2-0678")),
        MeetingPrompt(meetingName = "设计评审", meetingCode = "832 104 567", agendaAndTime = "明天 15:30"),
        PlanePrompt(airline = "东方航空", flightNumber = "MU5678", seatAndTime = "下周一 09:10 · 22C"),
        MoviePrompt(cinemaName = "CGV影城", seats = listOf("6排3座", "6排4座"), showTime = "周日 14:00"),
        TrainPrompt(trainNumber = "G88", seatAndTime = "下周二 07:15 · 08车02F"),
        DrinkPrompt(brand = DrinkBrand.Generic(DrinkCategory.FRUIT_TEA), pickupCode = "C056", content = "葡萄果茶 · 常温"),
        ParcelPrompt(brand = "中通", stage = "妈妈驿站", number = ParcelNumber.TrackingNo("ZT1234567890")),
        MeetingPrompt(meetingName = "项目复盘", meetingCode = "456 789 012", agendaAndTime = "周四 11:00"),
        PlanePrompt(airline = "南方航空", flightNumber = "CZ3101", seatAndTime = "下周三 12:40 · 15F")
    )

    AnyCloudTheme {
        IntelligentPromptScreenContent(
            intelligentPromptList = sampleIntelligentPromptList,
            selectedType = selectedType,
            onSelectedTypeChange = { selectedType = it }
        )
    }

}
