package com.baidaidai.anycloud.ui.component.intelligent.intelligentPromptScreen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.CarouselDefaults
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.annotation.DrawableRes
import com.baidaidai.anycloud.domain.intelligentlife.model.LifeStyle
import com.baidaidai.anycloud.ui.R

@Composable
fun IntelligentPromptFilterBar(
    selectedType: LifeStyle?,
    onSelectedTypeChange: (LifeStyle?) -> Unit,
    modifier: Modifier = Modifier
) {

    val carouselState = rememberCarouselState {
        LifeStyle.entries.size + 1
    }

    HorizontalMultiBrowseCarousel(
        state = carouselState,
        preferredItemWidth = 96.dp,
        itemSpacing = 2.dp,
        flingBehavior = CarouselDefaults.singleAdvanceFlingBehavior(state = carouselState),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(vertical = 6.dp)
            .clip(CircleShape)
            .selectableGroup()
    ) { index ->

        val type = LifeStyle.entries.getOrNull(index - 1)
        val label = when (type) {
            null -> stringResource(id = R.string.intelligent_prompt_type_all)
            LifeStyle.MOVIE -> stringResource(id = R.string.intelligent_prompt_type_movie)
            LifeStyle.TRAIN -> stringResource(id = R.string.intelligent_prompt_type_train)
            LifeStyle.PLANE -> stringResource(id = R.string.intelligent_prompt_type_plane)
            LifeStyle.MEETING -> stringResource(id = R.string.intelligent_prompt_type_meeting)
            LifeStyle.DRINK -> stringResource(id = R.string.intelligent_prompt_type_drink)
            LifeStyle.PARCEL -> stringResource(id = R.string.intelligent_prompt_type_parcel)
        }
        val icon = when (type) {
            null -> null
            LifeStyle.MOVIE -> R.drawable.material_symbols_ticket
            LifeStyle.TRAIN -> R.drawable.material_symbols_train
            LifeStyle.PLANE -> R.drawable.material_symbols_flight_takeoff
            LifeStyle.MEETING -> R.drawable.material_symbols_person_raised_hand
            LifeStyle.DRINK -> R.drawable.material_symbols_fastfood
            LifeStyle.PARCEL -> R.drawable.material_symbols_box
        }
        val shape = when (index) {
            0 -> RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 4.dp, bottomEnd = 4.dp)
            LifeStyle.entries.size -> RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 24.dp, bottomEnd = 24.dp)
            else -> RoundedCornerShape(4.dp)
        }

        FilterItem(
            label = label,
            icon = icon,
            selected = selectedType == type,
            onClick = { onSelectedTypeChange(type) },
            shape = shape,
            modifier = Modifier.maskClip(RectangleShape)
        )

    }

}

@Composable
private fun FilterItem(
    label: String,
    @DrawableRes icon: Int?,
    selected: Boolean,
    onClick: () -> Unit,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .fillMaxSize()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            ),
        contentAlignment = Alignment.Center
    ) {

        Surface(
            modifier = Modifier.fillMaxWidth().height(36.dp),
            shape = shape,
            color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = label,
                    modifier = Modifier.weight(weight = 1f, fill = false),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

    }

}

@PreviewLightDark
@Composable
private fun PreviewIntelligentPromptFilterBar() {

    var selectedType by rememberSaveable { mutableStateOf<LifeStyle?>(null) }
    MaterialTheme {
        IntelligentPromptFilterBar(
            selectedType = selectedType,
            onSelectedTypeChange = { selectedType = it },
            modifier = Modifier.padding(16.dp)
        )
    }

}
