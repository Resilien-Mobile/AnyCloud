package com.baidaidai.anycloud.ui.navigation.intro

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface AnyCloudIntroNavKey : NavKey

@Serializable
data object AnyCloudIntroWelcomeNavKey : AnyCloudIntroNavKey

@Serializable
data object AnyCloudIntroFeaturesNavKey : AnyCloudIntroNavKey

@Serializable
data object AnyCloudIntroPermissionsNavKey : AnyCloudIntroNavKey

@Serializable
data object AnyCloudIntroQuickTileNavKey : AnyCloudIntroNavKey

@Serializable
data object AnyCloudIntroFinishNavKey : AnyCloudIntroNavKey
