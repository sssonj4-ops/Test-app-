package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ConnectionMode
import com.example.model.VehicleType
import com.example.ui.components.VehicleMiniPreview
import com.example.ui.components.VehicleStage
import com.example.ui.theme.LedAmber
import com.example.ui.theme.LedCyan
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun ConnectionScreen(
    deviceIp: String,
    connectionMode: ConnectionMode,
    isWifiConnected: Boolean,
    onRetry: () -> Unit,
    onEnableDemo: () -> Unit,
    onSaveIp: (String) -> Unit
) {
    val context = LocalContext.current
    var showIpDialog by remember { mutableStateOf(false) }

    val pulse = rememberInfiniteTransition(label = "radarPulse")
    val ring1 by pulse.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "ring1"
    )
    val ring2 by pulse.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1800, delayMillis = 900, easing = LinearEasing), RepeatMode.Restart),
        label = "ring2"
    )

    val statusAccent = if (isWifiConnected) LedCyan else LedAmber

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Animated Radar Hub Emblem
        Box(
            modifier = Modifier.size(144.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxR = size.minDimension / 2f
                drawCircle(
                    color = statusAccent.copy(alpha = (1f - ring1) * 0.42f),
                    radius = maxR * ring1,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = statusAccent.copy(alpha = (1f - ring2) * 0.35f),
                    radius = maxR * ring2,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                statusAccent.copy(alpha = 0.24f),
                                MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    )
                    .border(1.5.dp, statusAccent.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    contentDescription = if (isWifiConnected) "وای‌فای متصل است" else "وای‌فای متصل نیست",
                    tint = statusAccent,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Telemetry status chip
        Surface(
            shape = RoundedCornerShape(99.dp),
            color = statusAccent.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(statusAccent)
                )
                Text(
                    text = when {
                        connectionMode == ConnectionMode.CHECKING -> "در حال جستجوی زنده کیت…"
                        isWifiConnected -> "وای‌فای متصل است · در انتظار پاسخ کیت"
                        else -> "وای‌فای گوشی متصل نیست"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = statusAccent
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = if (isWifiConnected) "آماده اتصال به کیت Mahz" else "به وای‌فای کیت وصل شوید",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "شبکه وای‌فای کیت ESP-07 را در گوشی انتخاب کنید. به‌محض برقراری ارتباط، داشبورد کنترلر به‌صورت خودکار باز می‌شود.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Device Endpoint Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "آدرس شبکه کیت",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "http://$deviceIp",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = LedCyan
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    IconButton(
                        onClick = { showIpDialog = true },
                        modifier = Modifier.testTag("edit_ip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "ویرایش آدرس IP",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Primary CTA
        Button(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("retry_connection_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("بررسی و اتصال مجدد", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_wifi_settings_button"),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Icon(Icons.Rounded.Wifi, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("تنظیمات وای‌فای", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }

            OutlinedButton(
                onClick = onEnableDemo,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("demo_mode_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LedAmber),
                border = BorderStroke(1.dp, LedAmber.copy(alpha = 0.55f)),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Icon(Icons.Rounded.Science, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("حالت آزمایشی", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
    }

    if (showIpDialog) {
        var ipInput by remember(deviceIp) { mutableStateOf(deviceIp) }
        AlertDialog(
            onDismissRequest = { showIpDialog = false },
            title = { Text("تغییر آدرس IP کیت") },
            text = {
                OutlinedTextField(
                    value = ipInput,
                    onValueChange = { ipInput = it },
                    label = { Text("آدرس IP (پیش‌فرض 192.168.4.1)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveIp(ipInput)
                    showIpDialog = false
                }) {
                    Text("ذخیره و بررسی")
                }
            },
            dismissButton = {
                TextButton(onClick = { showIpDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
fun VehiclePickerScreen(
    onSelectVehicle: (VehicleType) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.Top
    ) {
        StepPillBadge(stepText = "مرحله ۱ از ۲ · گاراژ خودروهای ایرانی")
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "خودرو یا موتور خود را انتخاب کنید",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "نمای واقعی چراغ‌های عقب و نورپردازی زنده در داشبورد بر اساس مدل انتخابی شما تنظیم می‌شود.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        val rows = remember { VehicleType.entries.chunked(2) }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { vehicle ->
                        val accent = if (vehicle == VehicleType.BIKE) LedAmber else LedCyan
                        val tag = when (vehicle) {
                            VehicleType.PEUGEOT_405 -> "pick_car_button"
                            VehicleType.BIKE -> "pick_bike_button"
                            else -> "pick_${vehicle.id}_button"
                        }
                        VehicleChoiceCard(
                            title = vehicle.labelFa,
                            subtitle = vehicle.subtitleFa,
                            vehicleType = vehicle,
                            accent = accent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag(tag),
                            onClick = { onSelectVehicle(vehicle) }
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun StepPillBadge(stepText: String) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = LedCyan.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, LedCyan.copy(alpha = 0.35f))
    ) {
        Text(
            text = stepText,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = LedCyan,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun VehicleChoiceCard(
    title: String,
    subtitle: String,
    vehicleType: VehicleType,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.38f)),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.06f), Color.Transparent)
                    )
                )
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            VehicleMiniPreview(
                vehicleType = vehicleType,
                accent = accent,
                lightsOn = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ChannelNamingScreen(
    vehicleType: VehicleType,
    lamp0On: Boolean,
    lamp1On: Boolean,
    ch0Name: String,
    ch1Name: String,
    swapChannels: Boolean = false,
    commandStatus: String = "",
    onTestChannel: (Int) -> Unit,
    onNameChange: (Int, String) -> Unit,
    onToggleSwapChannels: () -> Unit = {},
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("back_to_vehicle_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
            }
            Column {
                StepPillBadge(stepText = "مرحله ۲ از ۲ · کالیبراسیون خروجی")
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "تست و نام‌گذاری کانال‌ها",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "دکمه تست هر کانال را بزنید تا چراغ آن سمت روشن شود. در صورت برعکس بودن چپ و راست، دکمه جابه‌جایی را لمس کنید.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        VehicleStage(
            vehicleType = vehicleType,
            lamp0On = lamp0On,
            lamp1On = lamp1On,
            ch0Name = ch0Name.ifBlank { "چراغ چپ" },
            ch1Name = ch1Name.ifBlank { "چراغ راست" },
            activeEffectLabel = commandStatus.ifBlank { null },
            onToggleChannel = onTestChannel
        )

        Spacer(modifier = Modifier.height(12.dp))

        ChannelInputCard(
            channelIndex = 0,
            label = if (swapChannels) "چپ · خروجی ۲ کیت" else "چپ · خروجی ۱ کیت",
            placeholder = "مثلاً چراغ سمت چپ",
            value = ch0Name,
            isOn = lamp0On,
            accent = LedCyan,
            onTest = { onTestChannel(0) },
            onValueChange = { onNameChange(0, it) }
        )

        Spacer(modifier = Modifier.height(8.dp))

        SwapChannelsBridgeButton(
            swapped = swapChannels,
            onClick = onToggleSwapChannels
        )

        Spacer(modifier = Modifier.height(8.dp))

        ChannelInputCard(
            channelIndex = 1,
            label = if (swapChannels) "راست · خروجی ۱ کیت" else "راست · خروجی ۲ کیت",
            placeholder = "مثلاً چراغ سمت راست",
            value = ch1Name,
            isOn = lamp1On,
            accent = LedAmber,
            onTest = { onTestChannel(1) },
            onValueChange = { onNameChange(1, it) }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("save_channels_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("ذخیره و ورود به کنترلر", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun SwapChannelsBridgeButton(
    swapped: Boolean,
    onClick: () -> Unit
) {
    val accent = if (swapped) LedAmber else LedCyan
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("swap_channels_button"),
        shape = RoundedCornerShape(16.dp),
        color = if (swapped) LedAmber.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, if (swapped) LedAmber else MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapVert,
                    contentDescription = "جابه‌جایی کانال چپ و راست",
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "جابه‌جایی چراغ چپ و راست",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (swapped) LedAmber else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (swapped) {
                        "فعال ✓ · برای بازگشت دوباره لمس کنید"
                    } else {
                        "اگر دکمه چپ چراغ راست را روشن کرد، بزنید"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(99.dp),
                color = if (swapped) LedAmber.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surface
            ) {
                Text(
                    text = if (swapped) "جابه‌جا شده" else "جابه‌جا کن",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (swapped) LedAmber else LedCyan,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun ChannelInputCard(
    channelIndex: Int,
    label: String,
    placeholder: String,
    value: String,
    isOn: Boolean,
    accent: Color,
    onTest: () -> Unit,
    onValueChange: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isOn) 1.5.dp else 1.dp,
            color = if (isOn) accent else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onTest,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("test_channel_$channelIndex"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, if (isOn) accent else MaterialTheme.colorScheme.outline),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isOn) accent.copy(alpha = 0.18f) else Color.Transparent,
                    contentColor = if (isOn) accent else MaterialTheme.colorScheme.onSurface
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = "تست کانال ${channelIndex + 1}",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(if (isOn) "روشن" else "تست", fontWeight = FontWeight.Bold)
            }

            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(label) },
                placeholder = { Text(placeholder) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("channel_name_input_$channelIndex")
            )
        }
    }
}
