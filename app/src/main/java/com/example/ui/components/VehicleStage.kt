package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.VehicleType
import com.example.ui.theme.LedAmber
import com.example.ui.theme.LedCyan
import com.example.ui.theme.StageBackdropBottom
import com.example.ui.theme.StageBackdropTop
import com.example.ui.theme.StageChassisFill
import com.example.ui.theme.StatusOffline

@Composable
fun VehicleStage(
    vehicleType: VehicleType,
    lamp0On: Boolean,
    lamp1On: Boolean,
    ch0Name: String,
    ch1Name: String,
    activeEffectLabel: String? = null,
    compact: Boolean = false,
    onToggleCompact: (() -> Unit)? = null,
    onChangeVehicle: ((VehicleType) -> Unit)? = null,
    onToggleChannel: ((Int) -> Unit)? = null,
    onToggleBoth: (() -> Unit)? = null,
    onStopAll: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showCarPicker by remember { mutableStateOf(false) }
    var naturalLightMode by rememberSaveable { mutableStateOf(true) }

    // Realistic automotive LED rise/fall (55ms keeps fast strobes crisp while feeling optical)
    val ch0Glow by animateFloatAsState(
        targetValue = if (lamp0On) 1f else 0f,
        animationSpec = tween(durationMillis = 55),
        label = "ch0Glow"
    )
    val ch1Glow by animateFloatAsState(
        targetValue = if (lamp1On) 1f else 0f,
        animationSpec = tween(durationMillis = 55),
        label = "ch1Glow"
    )
    val stageCanvasHeight by animateDpAsState(
        targetValue = if (compact) 122.dp else 174.dp,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "stageHeight"
    )

    val leftBorderGlowColor = if (naturalLightMode && vehicleType != VehicleType.BIKE) Color(0xFFFF2E2E) else LedCyan
    val rightBorderGlowColor = if (naturalLightMode && vehicleType != VehicleType.BIKE) Color(0xFFFF2E2E) else LedAmber

    val borderBrush = Brush.horizontalGradient(
        colors = listOf(
            if (lamp1On) rightBorderGlowColor.copy(alpha = 0.72f) else Color(0xFF233046),
            Color(0xFF1D273A),
            if (lamp0On) leftBorderGlowColor.copy(alpha = 0.72f) else Color(0xFF233046)
        )
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "پیش‌نمایش زنده چراغ‌های ${vehicleType.labelFa}"
            },
        shape = RoundedCornerShape(24.dp),
        color = StageChassisFill,
        border = BorderStroke(1.dp, borderBrush),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            // Photorealistic Showroom Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageCanvasHeight)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF05070A))
            ) {
                if (carDrawableResFor(vehicleType) != null) {
                    IranianCarPhotoViewport(
                        vehicleType = vehicleType,
                        ch0Glow = ch0Glow,
                        ch1Glow = ch1Glow,
                        naturalLights = naturalLightMode,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawShowroomStage(ch0Glow, ch1Glow)
                        drawMotorcycleRear(ch0Glow, ch1Glow)
                    }
                }

                // Direct tap zones over left & right taillights
                if (onToggleChannel != null) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clickable(onClick = { onToggleChannel(0) })
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clickable(onClick = { onToggleChannel(1) })
                            )
                        }
                    }
                }

                // Top-Start: Interactive Car Model Switcher Pill + Compact Toggle
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 8.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color(0xC80C121E))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(99.dp))
                            .then(
                                if (onChangeVehicle != null) {
                                    Modifier.clickable { showCarPicker = true }
                                } else Modifier
                            )
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                            .testTag("stage_vehicle_picker_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            tint = LedCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = vehicleType.labelFa,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFE2E8F0)
                        )
                        if (onChangeVehicle != null) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "تعویض خودرو",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    if (carDrawableResFor(vehicleType) != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color(0xC80C121E))
                                .border(
                                    1.dp,
                                    if (naturalLightMode) Color(0xFFFF3B30).copy(alpha = 0.45f)
                                    else LedCyan.copy(alpha = 0.45f),
                                    RoundedCornerShape(99.dp)
                                )
                                .clickable { naturalLightMode = !naturalLightMode }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("stage_light_style_toggle")
                        ) {
                            Text(
                                text = if (naturalLightMode) "نور طبیعی" else "نور کیت",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (naturalLightMode) Color(0xFFFF7A70) else LedCyan
                            )
                        }
                    }

                    if (onToggleCompact != null) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(0xC80C121E))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                                .clickable(onClick = onToggleCompact)
                                .testTag("stage_compact_toggle"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (compact) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                                contentDescription = if (compact) "بزرگ‌نمایی پیش‌نمایش" else "جمع‌کردن پیش‌نمایش",
                                tint = Color(0xFFCBD5E1),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Top-End: Active effect pill
                if (!activeEffectLabel.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 8.dp, top = 8.dp)
                            .background(Color(0xCC131926), RoundedCornerShape(99.dp))
                            .border(1.dp, LedAmber.copy(alpha = 0.55f), RoundedCornerShape(99.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(LedAmber)
                        )
                        Text(
                            text = activeEffectLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = LedAmber,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hardware Switch Dock (spatial Left=ch0 -> Right=ch1 directly beneath each lamp)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChannelHardwareSwitch(
                        name = ch0Name,
                        isOn = lamp0On,
                        accent = LedCyan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stage_channel_0"),
                        onClick = onToggleChannel?.let { { it(0) } }
                    )

                    if (onToggleBoth != null && onStopAll != null) {
                        val bothOn = lamp0On && lamp1On
                        val anyActive = lamp0On || lamp1On || !activeEffectLabel.isNullOrBlank()
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    if (bothOn) LedCyan.copy(alpha = 0.22f)
                                    else Color(0xFF131A27)
                                )
                                .border(
                                    1.dp,
                                    if (bothOn) LedCyan else Color.White.copy(alpha = 0.09f),
                                    RoundedCornerShape(13.dp)
                                )
                                .clickable(onClick = onToggleBoth)
                                .testTag("stage_both_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = "روشن کردن هر دو چراغ",
                                tint = if (bothOn) LedCyan else Color(0xFF94A3B8),
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    if (anyActive) StatusOffline.copy(alpha = 0.20f)
                                    else Color(0xFF131A27)
                                )
                                .border(
                                    1.dp,
                                    if (anyActive) StatusOffline.copy(alpha = 0.75f)
                                    else Color.White.copy(alpha = 0.09f),
                                    RoundedCornerShape(13.dp)
                                )
                                .clickable(onClick = onStopAll)
                                .testTag("stage_stop_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PowerSettingsNew,
                                contentDescription = "خاموش کردن همه خروجی‌ها",
                                tint = if (anyActive) StatusOffline else Color(0xFF64748B),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    ChannelHardwareSwitch(
                        name = ch1Name,
                        isOn = lamp1On,
                        accent = LedAmber,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stage_channel_1"),
                        onClick = onToggleChannel?.let { { it(1) } }
                    )
                }
            }
        }
    }

    if (showCarPicker && onChangeVehicle != null) {
        VehicleGaragePickerDialog(
            selected = vehicleType,
            onSelect = { picked ->
                onChangeVehicle(picked)
                showCarPicker = false
            },
            onDismiss = { showCarPicker = false }
        )
    }
}

@Composable
private fun VehicleGaragePickerDialog(
    selected: VehicleType,
    onSelect: (VehicleType) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("انتخاب خودروی پیش‌نمایش") },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 390.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(VehicleType.entries, key = { it.id }) { v ->
                    val isSelected = v == selected
                    val accent = if (v == VehicleType.BIKE) LedAmber else LedCyan
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(15.dp))
                            .clickable { onSelect(v) }
                            .testTag("garage_pick_${v.id}"),
                        shape = RoundedCornerShape(15.dp),
                        color = if (isSelected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            if (isSelected) 1.6.dp else 1.dp,
                            if (isSelected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box {
                                VehicleMiniPreview(
                                    vehicleType = v,
                                    accent = accent,
                                    lightsOn = isSelected,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(68.dp)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "انتخاب شده",
                                        tint = accent,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = v.labelFa,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("بستن")
            }
        }
    )
}

@Composable
fun VehicleMiniPreview(
    vehicleType: VehicleType,
    accent: Color,
    lightsOn: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF05070A))
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
    ) {
        if (carDrawableResFor(vehicleType) != null) {
            IranianCarPhotoViewport(
                vehicleType = vehicleType,
                ch0Glow = if (lightsOn) 0.85f else 0.12f,
                ch1Glow = if (lightsOn) 0.85f else 0.12f,
                naturalLights = true,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawShowroomStage(if (lightsOn) 0.75f else 0.15f, if (lightsOn) 0.75f else 0.15f)
                drawMotorcycleRear(if (lightsOn) 0.85f else 0.15f, if (lightsOn) 0.85f else 0.15f)
            }
        }
    }
}

@Composable
private fun ChannelHardwareSwitch(
    name: String,
    isOn: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val bgColor by animateColorAsState(
        targetValue = if (isOn) accent.copy(alpha = 0.18f) else Color(0xFF121824),
        animationSpec = tween(80),
        label = "switchBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isOn) accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.08f),
        animationSpec = tween(80),
        label = "switchBorder"
    )

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(13.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(13.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.Center
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isOn) accent else Color(0xFF3E4B63))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isOn) Color.White else Color(0xFF9AA8BE),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isOn) "ON" else "OFF",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isOn) accent else Color(0xFF526078)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(if (isOn) accent else Color(0xFF1E2738))
        )
    }
}

private fun DrawScope.drawShowroomStage(ch0Glow: Float, ch1Glow: Float) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.78f

    drawRect(
        brush = Brush.verticalGradient(listOf(StageBackdropTop, StageBackdropBottom))
    )

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF1E2B42).copy(alpha = 0.36f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.12f),
            radius = w * 0.48f
        ),
        topLeft = Offset(w * 0.05f, -h * 0.25f),
        size = Size(w * 0.90f, h * 0.75f)
    )

    if (ch0Glow > 0.01f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(LedCyan.copy(alpha = 0.24f * ch0Glow), Color.Transparent),
                center = Offset(w * 0.22f, h * 0.52f),
                radius = w * 0.34f
            ),
            radius = w * 0.34f,
            center = Offset(w * 0.22f, h * 0.52f)
        )
    }
    if (ch1Glow > 0.01f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(LedAmber.copy(alpha = 0.24f * ch1Glow), Color.Transparent),
                center = Offset(w * 0.78f, h * 0.52f),
                radius = w * 0.34f
            ),
            radius = w * 0.34f,
            center = Offset(w * 0.78f, h * 0.52f)
        )
    }

    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFF2B3A54).copy(alpha = 0.75f),
                Color.Transparent
            )
        ),
        start = Offset(w * 0.04f, horizonY),
        end = Offset(w * 0.96f, horizonY),
        strokeWidth = 1.6f
    )
}

private fun DrawScope.drawMotorcycleRear(ch0Glow: Float, ch1Glow: Float) {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    if (ch0Glow > 0.01f) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(LedCyan.copy(alpha = 0.46f * ch0Glow), Color.Transparent),
                center = Offset(cx - w * 0.21f, h * 0.83f),
                radius = w * 0.22f
            ),
            topLeft = Offset(cx - w * 0.41f, h * 0.68f),
            size = Size(w * 0.40f, h * 0.28f)
        )
    }
    if (ch1Glow > 0.01f) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(LedAmber.copy(alpha = 0.46f * ch1Glow), Color.Transparent),
                center = Offset(cx + w * 0.21f, h * 0.83f),
                radius = w * 0.22f
            ),
            topLeft = Offset(cx + w * 0.01f, h * 0.68f),
            size = Size(w * 0.40f, h * 0.28f)
        )
    }

    drawRoundRect(
        color = Color(0xFF04060A),
        topLeft = Offset(cx - w * 0.068f, h * 0.56f),
        size = Size(w * 0.136f, h * 0.30f),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawLine(
        color = Color(0xFF233044),
        start = Offset(cx, h * 0.60f),
        end = Offset(cx, h * 0.84f),
        strokeWidth = 2f
    )

    drawOval(Color(0xFF475569), Offset(cx - w * 0.135f, h * 0.56f), Size(w * 0.048f, h * 0.095f))
    drawOval(Color(0xFF080C14), Offset(cx - w * 0.123f, h * 0.578f), Size(w * 0.024f, h * 0.055f))
    drawOval(Color(0xFF475569), Offset(cx + w * 0.087f, h * 0.56f), Size(w * 0.048f, h * 0.095f))
    drawOval(Color(0xFF080C14), Offset(cx + w * 0.099f, h * 0.578f), Size(w * 0.024f, h * 0.055f))

    drawRoundRect(
        color = Color(0xFF334155),
        topLeft = Offset(cx - w * 0.25f, h * 0.25f),
        size = Size(w * 0.50f, h * 0.036f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawOval(Color(0xFF243247), Offset(cx - w * 0.27f, h * 0.15f), Size(w * 0.07f, h * 0.05f))
    drawOval(Color(0xFF243247), Offset(cx + w * 0.20f, h * 0.15f), Size(w * 0.07f, h * 0.05f))

    drawRoundRect(
        color = Color(0xFF111827),
        topLeft = Offset(cx - w * 0.048f, h * 0.47f),
        size = Size(w * 0.096f, h * 0.12f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    val tailPath = Path().apply {
        moveTo(cx - w * 0.135f, h * 0.355f)
        lineTo(cx - w * 0.085f, h * 0.21f)
        lineTo(cx + w * 0.085f, h * 0.21f)
        lineTo(cx + w * 0.135f, h * 0.355f)
        lineTo(cx + w * 0.095f, h * 0.50f)
        lineTo(cx - w * 0.095f, h * 0.50f)
        close()
    }
    drawPath(tailPath, Brush.verticalGradient(listOf(Color(0xFF35455E), Color(0xFF1A2333))))
    drawPath(tailPath, Color(0xFF5A6D8C), style = Stroke(width = 1.4f))

    drawRoundRect(
        color = if (ch0Glow > 0.1f && ch1Glow > 0.1f) Color(0xFFF43F5E) else Color(0xFF5A1822),
        topLeft = Offset(cx - w * 0.068f, h * 0.41f),
        size = Size(w * 0.136f, h * 0.042f),
        cornerRadius = CornerRadius(8f, 8f)
    )

    drawLine(Color(0xFF64748B), Offset(cx - w * 0.085f, h * 0.47f), Offset(cx - w * 0.19f, h * 0.455f), 5f, StrokeCap.Round)
    drawLine(Color(0xFF64748B), Offset(cx + w * 0.085f, h * 0.47f), Offset(cx + w * 0.19f, h * 0.455f), 5f, StrokeCap.Round)

    drawLampPod(Offset(cx - w * 0.21f, h * 0.45f), w * 0.040f, LedCyan, ch0Glow)
    drawLampPod(Offset(cx + w * 0.21f, h * 0.45f), w * 0.040f, LedAmber, ch1Glow)
}

private fun DrawScope.drawLampPod(center: Offset, radius: Float, color: Color, glow: Float) {
    if (glow > 0.02f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = 0.84f * glow), color.copy(alpha = 0.28f * glow), Color.Transparent),
                center = center,
                radius = radius * 4.1f
            ),
            radius = radius * 4.1f,
            center = center
        )
    }
    drawCircle(if (glow > 0.05f) color else Color(0xFF2D3748), radius, center)
    if (glow > 0.1f) {
        drawCircle(Color.White.copy(alpha = 0.90f * glow), radius * 0.50f, center)
    }
}
