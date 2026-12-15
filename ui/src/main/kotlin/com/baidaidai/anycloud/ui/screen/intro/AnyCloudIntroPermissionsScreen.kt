package com.baidaidai.anycloud.ui.screen.intro

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.baidaidai.anycloud.domain.shizuku.ShizukuStatus
import com.baidaidai.anycloud.ui.R
import com.baidaidai.anycloud.ui.component.common.VerticalSpacer
import com.baidaidai.anycloud.ui.theme.getExpressiveListItemShape
import com.baidaidai.anycloud.ui.theme.getListItemColors
import com.baidaidai.anycloud.ui.viewmodel.intro.IntroPermissionsScreenViewModel

@Composable
fun AnyCloudIntroPermissionsScreen(
    modifier: Modifier = Modifier,
    cloudModifier: Modifier = Modifier,
    viewModel: IntroPermissionsScreenViewModel = hiltViewModel()
) {

    val context = LocalContext.current
    val activity = context as Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()
    val shizukuStatus by viewModel.shizukuStatus.collectAsState()
    var hasRequestedNotifications by rememberSaveable { mutableStateOf(false) }
    var hasRequestedMicrophone by rememberSaveable { mutableStateOf(false) }

    fun refreshPermissionStatus() {

        val areNotificationsEnabled = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED && NotificationManagerCompat.from(context).areNotificationsEnabled()
        val isMicrophoneGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        val powerManager = context.getSystemService(PowerManager::class.java)
        val isBatteryUnrestricted = powerManager.isIgnoringBatteryOptimizations(context.packageName)
        val accessibilityManager = context.getSystemService(AccessibilityManager::class.java)
        val isScreenshotAccessibilityEnabled = accessibilityManager
            .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { info ->
                info.resolveInfo.serviceInfo.packageName == context.packageName &&
                    info.resolveInfo.serviceInfo.name == "com.baidaidai.anycloud.ui.service.IntelligentPromptAccessibilityService"
            }
        viewModel.syncPermissionStatus(
            areNotificationsEnabled = areNotificationsEnabled,
            isMicrophoneGranted = isMicrophoneGranted,
            isBatteryUnrestricted = isBatteryUnrestricted,
            isScreenshotAccessibilityEnabled = isScreenshotAccessibilityEnabled
        )

    }

    fun openAppSettings() {

        context.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            )
        )

    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        refreshPermissionStatus()
    }
    val microphonePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        refreshPermissionStatus()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshPermissionStatus()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        refreshPermissionStatus()
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionIcons = listOf(
        R.drawable.material_symbols_notification_settings,
        R.drawable.material_symbols_battery_profile,
        R.drawable.material_symbols_mic,
        R.drawable.material_symbols_add_a_photo,
        R.drawable.material_shizuku_icon
    )

    Column(
        modifier = modifier.fillMaxSize()
            .verticalScroll(state = rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(id = R.drawable.material_symbols_cloud),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = cloudModifier.size(size = 64.dp)
        )
        VerticalSpacer(height = 24.dp)
        Text(
            text = stringResource(id = R.string.anycloud_intro_prepare_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        VerticalSpacer(height = 24.dp)
        IntroPermissionRow(
            title = stringResource(id = R.string.anycloud_intro_notifications),
            description = stringResource(id = R.string.anycloud_intro_required),
            icon = permissionIcons[0],
            shape = getExpressiveListItemShape(
                index = 0,
                list = permissionIcons
            ),
            isGranted = uiState.areNotificationsEnabled,
            onClick = {
                val isPermissionGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (isPermissionGranted || (hasRequestedNotifications && !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS))) {
                    openAppSettings()
                } else {
                    hasRequestedNotifications = true
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        )
        VerticalSpacer(height = 2.dp)
        IntroPermissionRow(
            title = stringResource(id = R.string.anycloud_intro_background),
            description = stringResource(id = R.string.anycloud_intro_background_description),
            icon = permissionIcons[1],
            shape = getExpressiveListItemShape(
                index = 1,
                list = permissionIcons
            ),
            isGranted = uiState.isBatteryUnrestricted,
            onClick = {
                val intent = Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.fromParts("package", context.packageName, null)
                )
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                } else {
                    openAppSettings()
                }
            }
        )
        VerticalSpacer(height = 2.dp)
        IntroPermissionRow(
            title = stringResource(id = R.string.anycloud_intro_microphone),
            description = stringResource(id = R.string.anycloud_intro_microphone_description),
            icon = permissionIcons[2],
            shape = getExpressiveListItemShape(
                index = 2,
                list = permissionIcons
            ),
            isGranted = uiState.isMicrophoneGranted,
            onClick = {
                if (hasRequestedMicrophone && !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.RECORD_AUDIO)) {
                    openAppSettings()
                } else {
                    hasRequestedMicrophone = true
                    microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        )
        VerticalSpacer(height = 2.dp)
        IntroPermissionRow(
            title = stringResource(id = R.string.anycloud_intro_accessibility),
            description = stringResource(id = R.string.anycloud_intro_accessibility_description),
            icon = permissionIcons[3],
            shape = getExpressiveListItemShape(
                index = 3,
                list = permissionIcons
            ),
            isGranted = uiState.isScreenshotAccessibilityEnabled,
            onClick = {
                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        )
        VerticalSpacer(height = 2.dp)
        IntroPermissionRow(
            title = stringResource(id = R.string.anycloud_intro_shizuku),
            description = stringResource(
                id = if (shizukuStatus == ShizukuStatus.UNAVAILABLE) R.string.anycloud_intro_shizuku_unavailable else R.string.anycloud_intro_shizuku_description
            ),
            icon = permissionIcons[4],
            shape = getExpressiveListItemShape(
                index = 4,
                list = permissionIcons
            ),
            isGranted = shizukuStatus == ShizukuStatus.AUTHORIZED,
            enabled = shizukuStatus != ShizukuStatus.UNAVAILABLE,
            onClick = viewModel::requestShizukuPermission
        )
    }

}

@Composable
private fun IntroPermissionRow(
    title: String,
    description: String,
    icon: Int,
    shape: Shape,
    isGranted: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true
) {

    ListItem(
        headlineContent = { Text(text = title) },
        supportingContent = { Text(text = description) },
        leadingContent = {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                modifier = Modifier.size(size = 24.dp)
            )
        },
        trailingContent = {
            TextButton(
                onClick = onClick,
                enabled = enabled && !isGranted
            ) {
                Text(
                    text = stringResource(
                        id = if (isGranted) R.string.anycloud_intro_granted else R.string.anycloud_intro_allow
                    )
                )
            }
        },
        colors = getListItemColors(),
        modifier = Modifier.clip(shape = shape)
    )

}
