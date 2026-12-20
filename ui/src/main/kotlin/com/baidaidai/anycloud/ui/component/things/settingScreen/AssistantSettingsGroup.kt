package com.baidaidai.anycloud.ui.component.things.settingScreen

import androidx.collection.intListOf
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorPosition
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.baidaidai.anycloud.domain.intelligentlife.model.AssistantProvider
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.component.common.VerticalSpacer
import com.baidaidai.anycloud.ui.theme.ExpressiveListItemPosition
import com.baidaidai.anycloud.ui.theme.getExpressiveListItemShape
import com.baidaidai.anycloud.ui.theme.getListItemColors
import com.baidaidai.anycloud.ui.theme.AnyCloudTheme
import com.baidaidai.anycloud.ui.viewmodel.things.SettingScreenUiState

@Composable
fun AssistantSettingsGroup(
    assistantProvider: AssistantProvider,
    savedApiKey: String?,
    settingScreenUiState: SettingScreenUiState,
    onAssistantProviderSelected: (AssistantProvider) -> Unit,
    onApiKeySubmit: (String, () -> Unit) -> Unit,
    onMenuExpandedChange: (Boolean) -> Unit,
    onApiKeyFocusedChange: (Boolean) -> Unit,
    onApiKeyVisibleChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {

    // 密钥草稿
    var apiKey by remember(assistantProvider) { mutableStateOf(savedApiKey.orEmpty()) }
    var submittedApiKey by remember(assistantProvider) { mutableStateOf(savedApiKey.orEmpty()) }

    // 测量与菜单定位
    var providerHeight by remember { mutableIntStateOf(0) }
    val providerHeightDp = with(LocalDensity.current) { providerHeight.toDp() }
    val focusManager = LocalFocusManager.current
    val popupPositionProvider = MenuDefaults.rememberDropdownMenuPopupPositionProvider(
        dropdownMenuAnchorPosition = MenuAnchorPosition.Custom(
            xCandidates = {
                intListOf(
                    anchorBounds.right - menuSize.width
                )
            },
            yCandidates = {
                intListOf(
                    anchorBounds.bottom
                )
            }
        ),
        offset = DpOffset(
            x = 0.dp,
            y = 4.dp
        )
    )

    // String Resource
    val locallyLabel = stringResource(id = R.string.setting_screen_assistant_locally)
    val apiKeyDescription = stringResource(id = R.string.setting_screen_assistant_api_key_placeholder)
    val assistantProviderNameMap = mapOf(
        AssistantProvider.LOCALLY to locallyLabel,
        AssistantProvider.OPEN_AI to "OpenAI",
        AssistantProvider.DEEP_SEEK to "DeepSeek"
    )
    val assistantProviderName = assistantProviderNameMap.getValue(
        key = assistantProvider
    )

    // UI 区域
    Column(modifier = modifier) {
        // 提供商菜单
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { size ->
                    providerHeight = size.height
                }
        ) {
            ListItem(
                headlineContent = {
                    Text(text = stringResource(id = R.string.setting_screen_assistant_provider))
                },
                supportingContent = {
                    Text(text = assistantProviderName)
                },
                leadingContent = {
                    Icon(
                        painter = painterResource(id = R.drawable.material_symbols_neurology),
                        contentDescription = null
                    )
                },
                trailingContent = {
                    Icon(
                        painter = painterResource(id = R.drawable.material_symbols_arrow_drop_down),
                        contentDescription = null
                    )
                },
                colors = getListItemColors(),
                modifier = Modifier
                    .clip(
                        shape = getExpressiveListItemShape(
                            position = if (assistantProvider == AssistantProvider.LOCALLY) {
                                ExpressiveListItemPosition.SINGLE
                            } else {
                                ExpressiveListItemPosition.FIRST
                            }
                        )
                    )
                    .clickable { onMenuExpandedChange(true) }
            )
            DropdownMenuPopup(
                expanded = settingScreenUiState.isMenuExpanded,
                onDismissRequest = { onMenuExpandedChange(false) },
                popupPositionProvider = popupPositionProvider
            ) {
                DropdownMenuGroup(
                    shapes = MenuDefaults.groupShapes()
                ) {
                    AssistantProvider.entries.forEachIndexed { index, option ->
                        DropdownMenuItem(
                            checked = assistantProvider == option,
                            onCheckedChange = {
                                onMenuExpandedChange(false)
                                if (assistantProvider != option) {
                                    onAssistantProviderSelected(option)
                                }
                            },
                            text = {
                                Text(
                                    text = assistantProviderNameMap.getValue(
                                        key = option
                                    )
                                )
                            },
                            shapes = MenuDefaults.itemShape(
                                index = index,
                                count = AssistantProvider.entries.size
                            )
                        )
                    }
                }
            }
        }

        // 密钥输入
        AnimatedVisibility(
            visible = assistantProvider != AssistantProvider.LOCALLY,
            enter = expandVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                expandFrom = Alignment.Top
            ) + fadeIn(),
            exit = shrinkVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                shrinkTowards = Alignment.Top
            ) + fadeOut()
        ) {
            Column {
                VerticalSpacer(height = 2.dp)

                Column(
                    modifier = Modifier
                        .clip(
                            shape = getExpressiveListItemShape(
                                position = ExpressiveListItemPosition.LAST
                            )
                        )
                        .background(color = getListItemColors().containerColor)
                ) {
                    BasicTextField(
                        value = if (settingScreenUiState.isApiKeyFocused || settingScreenUiState.isApiKeyVisible) apiKey else "",
                        onValueChange = { value ->
                            apiKey = value
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = providerHeightDp)
                            .onFocusChanged { focusState ->
                                onApiKeyFocusedChange(focusState.isFocused)
                            }
                            .semantics {
                                contentDescription = apiKeyDescription
                            },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        cursorBrush = SolidColor(value = MaterialTheme.colorScheme.primary),
                        singleLine = true,
                        visualTransformation = if (settingScreenUiState.isApiKeyVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        decorationBox = { innerTextField ->
                            ListItem(
                                headlineContent = {
                                    Box {
                                        if ((!settingScreenUiState.isApiKeyFocused && !settingScreenUiState.isApiKeyVisible) || apiKey.isEmpty()) {
                                            Text(
                                                text = stringResource(
                                                    id = if (assistantProvider == AssistantProvider.DEEP_SEEK) {
                                                        R.string.setting_screen_deepseek_api_key_placeholder
                                                    } else {
                                                        R.string.setting_screen_openai_api_key_placeholder
                                                    }
                                                ),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                            )
                                        }
                                        innerTextField()
                                    }
                                },
                                colors = getListItemColors()
                            )
                        }
                    )

                    HorizontalDivider()

                    // 密钥显示和提交
                    ListItem(
                        headlineContent = {
                            Text(
                                text = stringResource(id = R.string.setting_screen_assistant_api_key_show),
                                modifier = Modifier.offset(x = (-27).dp)
                            )
                        },
                        leadingContent = {
                            Checkbox(
                                checked = settingScreenUiState.isApiKeyVisible,
                                onCheckedChange = onApiKeyVisibleChange,
                                modifier = Modifier.offset(x = (-15).dp)
                            )
                        },
                        trailingContent = {
                            Button(
                                onClick = {
                                    onApiKeySubmit(apiKey) {
                                        submittedApiKey = apiKey
                                        focusManager.clearFocus()
                                    }
                                },
                                enabled = apiKey != submittedApiKey
                            ) {
                                Text(text = stringResource(id = R.string.setting_screen_assistant_api_key_submit_button))
                            }
                        },
                        colors = getListItemColors()
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun AssistantSettingsGroupPreview() {

    AnyCloudTheme {
        Column {
            AssistantSettingsGroup(
                assistantProvider = AssistantProvider.LOCALLY,
                savedApiKey = null,
                settingScreenUiState = SettingScreenUiState(),
                onAssistantProviderSelected = {},
                onApiKeySubmit = { _, _ -> },
                onMenuExpandedChange = {},
                onApiKeyFocusedChange = {},
                onApiKeyVisibleChange = {}
            )
            VerticalSpacer(height = 12.dp)
            AssistantSettingsGroup(
                assistantProvider = AssistantProvider.DEEP_SEEK,
                savedApiKey = "",
                settingScreenUiState = SettingScreenUiState(),
                onAssistantProviderSelected = {},
                onApiKeySubmit = { _, _ -> },
                onMenuExpandedChange = {},
                onApiKeyFocusedChange = {},
                onApiKeyVisibleChange = {}
            )
        }
    }

}
