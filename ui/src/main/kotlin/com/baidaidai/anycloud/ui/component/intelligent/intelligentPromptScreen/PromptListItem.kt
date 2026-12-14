package com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkBrand
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkCategory
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IllegalPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.MeetingPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.MoviePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelNumber
import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.PlanePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.TrainPrompt
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme
import com.baidaidai.anycloud.ui.theme.getExpressiveListItemShape

/**
 * 未审
 */
@Composable
fun PromptListItem(
    prompt: IntelligentPrompt,
    modifier: Modifier = Modifier
) {

    val title = when (prompt) {
        is MoviePrompt -> stringResource(id = R.string.intelligent_prompt_type_movie)
        is TrainPrompt -> stringResource(id = R.string.intelligent_prompt_type_train)
        is PlanePrompt -> stringResource(id = R.string.intelligent_prompt_type_plane)
        is MeetingPrompt -> stringResource(id = R.string.intelligent_prompt_type_meeting)
        is DrinkPrompt -> stringResource(id = R.string.intelligent_prompt_type_drink)
        is ParcelPrompt -> stringResource(id = R.string.intelligent_prompt_type_parcel)
        IllegalPrompt -> stringResource(id = R.string.intelligent_prompt_type_unrecognized)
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
private fun PreviewPromptListItem() {

    val prompts: List<IntelligentPrompt> = listOf(
        MoviePrompt(
            cinemaName = "万达影城",
            seats = listOf("5排9座", "5排10座"),
            showTime = "19:30"
        ),
        TrainPrompt(
            trainNumber = "G1234",
            seatAndTime = "08:30 · 05车12A"
        ),
        PlanePrompt(
            airline = "中国国航",
            flightNumber = "CA1234",
            seatAndTime = "16:20 · 18A"
        ),
        MeetingPrompt(
            meetingName = "产品周会",
            meetingCode = "123 456 789",
            agendaAndTime = "14:00"
        ),
        DrinkPrompt(
            brand = DrinkBrand.Generic(category = DrinkCategory.COFFEE),
            pickupCode = "A123",
            content = "冰美式 · 少冰"
        ),
        ParcelPrompt(
            brand = "顺丰",
            stage = "菜鸟驿站",
            number = ParcelNumber.PickupCode(raw = "5-10-1011")
        ),
        IllegalPrompt
    )

    AnyCloudTheme {
        Column(
            modifier = Modifier
                .background(color = MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            prompts.forEachIndexed { index, prompt ->
                PromptListItem(
                    prompt = prompt,
                    modifier = Modifier.clip(
                        shape = getExpressiveListItemShape(
                            index = index,
                            list = prompts
                        )
                    )
                )
            }
        }
    }

}
