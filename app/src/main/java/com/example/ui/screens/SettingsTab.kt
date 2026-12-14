package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NetworkPing
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StoredAppSettings
import com.example.model.ConnectionMode
import com.example.model.ThemeMode
import com.example.model.VehicleType
import com.example.ui.components.VehicleMiniPreview
import com.example.ui.theme.LedAmber
import com.example.ui.theme.LedCyan
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StatusOffline
import com.example.ui.theme.StatusOnline

@Composable
fun SettingsTab(
    settings: StoredAppSettings,
    connectionMode: ConnectionMode,
    demoMode: Boolean,
    lastLatencyMs: Long?,
    lastCommandLog: String,
    onSaveIp: (String) -> Unit,
    onBindWifiChange: (Boolean) -> Unit,
    onPingNow: () -> Unit,
    onToggleDemo: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onUpdateVehicleAndChannels: (VehicleType, String, String, Boolean) -> Unit,
    onResetOnboarding: () -> Unit
) {
    var ipField by remember(settings.deviceIp) { mutableStateOf(settings.deviceIp) }
    var ch0Field by remember(settings.channel0Name) { mutableStateOf(settings.channel0Name) }
    var ch1Field by remember(settings.channel1Name) { mutableStateOf(settings.channel1Name) }
    var vehicleChoice by remember(settings.vehicleType) { mutableStateOf(settings.vehicleType) }
    var swapChoice by remember(settings.swapChannels) { mutableStateOf(settings.swapChannels) }
    var showResetDialog by remember { mutableStateOf(false) }

    val statusText = when {
        demoMode -> "حالت آزمایشی فعال است"
        connectionMode == ConnectionMode.ONLINE -> "متصل به کیت ESP-07"
        connectionMode == ConnectionMode.CHECKING -> "در حال بررسی ارتباط…"
        else -> "کیت در دسترس نیست"
    }
    val statusColor = when {
        demoMode -> LedAmber
        connectionMode == ConnectionMode.ONLINE -> StatusOnline
        connectionMode == ConnectionMode.CHECKING -> LedCyan
        else -> StatusOffline
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. ESP-07 Connection & Telemetry Console
        item {
            SettingsSectionCard(
                title = "اتصال و عیب‌یابی کیت ESP-07",
                icon = Icons.Rounded.Router,
                accent = statusColor
            ) {
                // Telemetry Hero Banner
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = statusColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.titleSmall,
                                color = statusColor
                            )
                        }
                        if (!demoMode && connectionMode == ConnectionMode.ONLINE && lastLatencyMs != null) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = statusColor.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "${lastLatencyMs}ms",
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = ipField,
                    onValueChange = { ipField = it },
                    label = { Text("آدرس IP کیت") },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onSaveIp(ipField) },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Text("ذخیره IP", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onPingNow,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("ping_now_button"),
                        shape = RoundedCornerShape(13.dp)
                    ) {
                        Icon(Icons.Rounded.NetworkPing, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تست پینگ", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("مسیریابی مستقیم روی وای‌فای", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "جلوگیری از تداخل اینترنت سیم‌کارت با وای‌فای کیت",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.bindWifi,
                            onCheckedChange = onBindWifiChange,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = LedCyan)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onToggleDemo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("toggle_demo_settings_button"),
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, LedAmber.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LedAmber)
                ) {
                    Icon(Icons.Rounded.Science, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (demoMode) "خروج از حالت آزمایشی و اتصال واقعی" else "فعال‌سازی حالت آزمایشی",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Subtle Telemetry Log Strip
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Terminal,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = lastCommandLog,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 2. Vehicle & Channels Configuration
        item {
            SettingsSectionCard(
                title = "وسیله نقلیه و کانال‌های خروجی",
                icon = Icons.Rounded.DirectionsCar,
                accent = LedCyan
            ) {
                val vehicleRows = remember { VehicleType.entries.chunked(2) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    vehicleRows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { vehicle ->
                                val itemAccent = if (vehicle == VehicleType.BIKE) LedAmber else LedCyan
                                VehicleCompactChoice(
                                    title = vehicle.labelFa,
                                    subtitle = vehicle.subtitleFa,
                                    vehicleType = vehicle,
                                    selected = vehicleChoice == vehicle,
                                    accent = itemAccent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_vehicle_${vehicle.id}"),
                                    onClick = { vehicleChoice = vehicle }
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = ch0Field,
                    onValueChange = { ch0Field = it },
                    label = { Text("نام کانال چپ (آبی)") },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(LedCyan)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = ch1Field,
                    onValueChange = { ch1Field = it },
                    label = { Text("نام کانال راست (کهربایی)") },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(LedAmber)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                tint = if (swapChoice) LedAmber else LedCyan
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("جابه‌جایی چراغ چپ و راست", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (swapChoice) "خروجی ۲ برای چپ · خروجی ۱ برای راست"
                                    else "اگر چراغ چپ و راست برعکس است فعال کنید",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = swapChoice,
                            onCheckedChange = { swapChoice = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = LedAmber),
                            modifier = Modifier.testTag("settings_swap_channels_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { onUpdateVehicleAndChannels(vehicleChoice, ch0Field, ch1Field, swapChoice) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_vehicle_settings_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ذخیره مشخصات وسیله و کانال‌ها", fontWeight = FontWeight.Bold)
                }
            }
        }

        // 3. Appearance Selector
        item {
            SettingsSectionCard(
                title = "ظاهر و تم کاکپیت",
                icon = Icons.Rounded.Palette,
                accent = LedAmber
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val items = listOf(
                        Triple(ThemeMode.DARK, "تیره", Icons.Rounded.DarkMode),
                        Triple(ThemeMode.LIGHT, "روشن", Icons.Rounded.LightMode),
                        Triple(ThemeMode.SYSTEM, "سیستم", Icons.Rounded.BrightnessAuto)
                    )
                    items.forEach { (mode, label, icon) ->
                        val selected = settings.themeMode == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onThemeChange(mode) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) LedCyan.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(
                                if (selected) 1.3.dp else 1.dp,
                                if (selected) LedCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (selected) LedCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) LedCyan else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Reset Onboarding
        item {
            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_setup_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusOffline),
                border = BorderStroke(1.dp, StatusOffline.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("راه‌اندازی مجدد وسیله و کانال‌ها", fontWeight = FontWeight.Bold)
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("راه‌اندازی مجدد") },
            text = { Text("آیا مطمئن هستید که می‌خواهید به صفحه انتخاب وسیله و کالیبراسیون کانال‌ها برگردید؟ افکت‌های ذخیره شده شما حفظ خواهند شد.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetOnboarding()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusOffline)
                ) {
                    Text("بله، تنظیم مجدد")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.78f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun VehicleCompactChoice(
    title: String,
    subtitle: String,
    vehicleType: VehicleType,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            VehicleMiniPreview(
                vehicleType = vehicleType,
                accent = accent,
                lightsOn = selected,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
