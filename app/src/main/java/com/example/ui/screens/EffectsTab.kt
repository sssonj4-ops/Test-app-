package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EffectSequenceItem
import com.example.model.EffectStep
import com.example.model.LightEffect
import com.example.model.PresetEffects
import com.example.ui.LampVisualState
import com.example.ui.components.EffectComposerCard
import com.example.ui.theme.LedAmber
import com.example.ui.theme.LedCyan
import com.example.ui.theme.LocalIsDarkCockpit
import com.example.ui.theme.StatusOffline
import kotlinx.coroutines.flow.StateFlow

private fun normalizeFaSearch(text: String): String =
    text.trim().lowercase().replace('چ', 'ج').replace('ی', 'ي').replace('ک', 'ك')

private enum class EffectsScope(val labelFa: String) {
    ALL("همه"),
    PRESETS("آماده"),
    CUSTOM("شخصی")
}

@Composable
fun EffectsTab(
    ch0Name: String,
    ch1Name: String,
    lampStateFlow: StateFlow<LampVisualState>,
    activeEffectName: String?,
    customEffects: List<LightEffect>,
    composerItems: List<EffectSequenceItem>,
    onToggleEffect: (LightEffect) -> Unit,
    onEditEffect: (LightEffect) -> Unit,
    onDeleteCustomEffect: (LightEffect) -> Unit,
    onManualChannel: (Int) -> Unit,
    onToggleBoth: () -> Unit,
    onStopAll: () -> Unit,
    onAddComposerItem: (LightEffect, Int) -> Unit,
    onUpdateComposerItemRepeat: (Long, Int) -> Unit,
    onMoveComposerItem: (Int, Int) -> Unit,
    onRemoveComposerItem: (Long) -> Unit,
    onClearComposer: () -> Unit,
    onTogglePlayComposer: () -> Unit,
    onSaveComposer: (String) -> Boolean
) {
    val presetCategories = remember {
        listOf("همه") + PresetEffects.builtIn.map { it.category }.distinct()
    }
    var selectedScope by remember { mutableStateOf(EffectsScope.ALL) }
    var selectedCategory by remember { mutableStateOf("همه") }
    var searchQuery by remember { mutableStateOf("") }
    var composerExpanded by rememberSaveable { mutableStateOf(false) }

    val cleanQuery = normalizeFaSearch(searchQuery)
    val filteredCustom = remember(customEffects, cleanQuery) {
        if (cleanQuery.isEmpty()) customEffects
        else customEffects.filter {
            normalizeFaSearch(it.name).contains(cleanQuery) ||
                normalizeFaSearch(it.category).contains(cleanQuery)
        }
    }
    val filteredPresets = remember(selectedCategory, cleanQuery) {
        PresetEffects.builtIn.filter { fx ->
            val matchCat = selectedCategory == "همه" || fx.category == selectedCategory
            val matchQuery = cleanQuery.isEmpty() ||
                normalizeFaSearch(fx.name).contains(cleanQuery) ||
                normalizeFaSearch(fx.category).contains(cleanQuery) ||
                (fx.subtitle != null && normalizeFaSearch(fx.subtitle).contains(cleanQuery))
            matchCat && matchQuery
        }
    }

    val isComposerPlaying = activeEffectName == "__composer__"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Collapsible Sequence Composer Banner — keeps Effects immediately visible on launch!
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ComposerDrawerBanner(
                    itemCount = composerItems.size,
                    isPlaying = isComposerPlaying,
                    expanded = composerExpanded,
                    onToggleExpand = { composerExpanded = !composerExpanded },
                    onQuickPlayToggle = onTogglePlayComposer
                )

                AnimatedVisibility(
                    visible = composerExpanded,
                    enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
                ) {
                    val allAvailable = remember(customEffects) {
                        PresetEffects.builtIn + customEffects
                    }
                    EffectComposerCard(
                        availableEffects = allAvailable,
                        composerItems = composerItems,
                        isPlayingComposer = isComposerPlaying,
                        onAddItem = onAddComposerItem,
                        onUpdateItemRepeat = onUpdateComposerItemRepeat,
                        onMoveItem = onMoveComposerItem,
                        onRemoveItem = onRemoveComposerItem,
                        onClearAll = onClearComposer,
                        onTogglePlay = onTogglePlayComposer,
                        onSaveComposed = onSaveComposer
                    )
                }
            }
        }

        // Clean Floating Search + Scope Switcher + Category Strip (no heavy box wrapper)
        item {
            val shownCount = when (selectedScope) {
                EffectsScope.ALL -> filteredCustom.size + filteredPresets.size
                EffectsScope.PRESETS -> filteredPresets.size
                EffectsScope.CUSTOM -> filteredCustom.size
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Sleek 3-way segmented pill
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        modifier = Modifier.weight(1.15f)
                    ) {
                        Row(
                            modifier = Modifier.padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            EffectsScope.entries.forEach { scope ->
                                val selected = selectedScope == scope
                                val accent = when (scope) {
                                    EffectsScope.PRESETS -> LedAmber
                                    EffectsScope.CUSTOM -> LedCyan
                                    EffectsScope.ALL -> MaterialTheme.colorScheme.primary
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (selected) accent.copy(alpha = 0.20f) else Color.Transparent)
                                        .clickable { selectedScope = scope }
                                        .testTag("scope_chip_${scope.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = scope.labelFa,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Compact Glass Search Field
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (searchQuery.isNotEmpty()) LedCyan.copy(alpha = 0.75f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "جست‌وجوی افکت",
                                tint = if (searchQuery.isNotEmpty()) LedCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "جست‌وجو ($shownCount)…",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(LedCyan),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("effects_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .clickable { searchQuery = "" },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "پاک کردن جست‌وجو",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Horizontal Category Filter Pills
                if (selectedScope != EffectsScope.CUSTOM) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        presetCategories.forEach { category ->
                            val isSelected = selectedCategory == category
                            val chipBg by animateColorAsState(
                                targetValue = if (isSelected) LedCyan.copy(alpha = 0.20f)
                                else MaterialTheme.colorScheme.surface,
                                animationSpec = tween(150),
                                label = "catChipBg"
                            )
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .clickable { selectedCategory = category }
                                    .testTag("category_chip_$category"),
                                shape = RoundedCornerShape(99.dp),
                                color = chipBg,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) LedCyan.copy(alpha = 0.7f)
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                )
                            ) {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) LedCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Custom Effects Section
        if (selectedScope != EffectsScope.PRESETS && filteredCustom.isNotEmpty()) {
            item {
                SectionLabelRow(
                    title = "افکت‌های شخصی‌سازی",
                    count = filteredCustom.size,
                    accent = LedCyan,
                    icon = Icons.Rounded.Tune
                )
            }
            items(filteredCustom, key = { "custom_${it.id}" }) { fx ->
                EffectCard(
                    effect = fx,
                    isActive = activeEffectName == fx.name,
                    onToggle = { onToggleEffect(fx) },
                    onEdit = { onEditEffect(fx) },
                    onDelete = { onDeleteCustomEffect(fx) }
                )
            }
        }

        // Built-in Presets Section
        if (selectedScope != EffectsScope.CUSTOM && filteredPresets.isNotEmpty()) {
            if (selectedScope == EffectsScope.ALL && filteredCustom.isNotEmpty()) {
                item {
                    SectionLabelRow(
                        title = "افکت‌های آماده",
                        count = filteredPresets.size,
                        accent = LedAmber,
                        icon = Icons.Rounded.Bolt
                    )
                }
            }
            items(filteredPresets, key = { "preset_${it.id}" }) { fx ->
                EffectCard(
                    effect = fx,
                    isActive = activeEffectName == fx.name,
                    onToggle = { onToggleEffect(fx) },
                    onEdit = { onEditEffect(fx) },
                    onDelete = null
                )
            }
        }

        val isEmptyResult = when (selectedScope) {
            EffectsScope.CUSTOM -> filteredCustom.isEmpty()
            EffectsScope.PRESETS -> filteredPresets.isEmpty()
            EffectsScope.ALL -> filteredCustom.isEmpty() && filteredPresets.isEmpty()
        }
        if (isEmptyResult) {
            item {
                EffectsEmptyStateCard(
                    isNoCustomYet = selectedScope == EffectsScope.CUSTOM && customEffects.isEmpty(),
                    hasActiveFilter = cleanQuery.isNotEmpty() || selectedCategory != "همه",
                    onResetFilter = {
                        searchQuery = ""
                        selectedCategory = "همه"
                    }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun ComposerDrawerBanner(
    itemCount: Int,
    isPlaying: Boolean,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onQuickPlayToggle: () -> Unit
) {
    val accent = if (isPlaying) LedAmber else LedCyan
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("composer_banner_toggle"),
        shape = RoundedCornerShape(16.dp),
        color = if (isPlaying) LedAmber.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isPlaying || expanded) 1.2.dp else 1.dp,
            color = if (isPlaying) LedAmber else if (expanded) LedCyan.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesomeMotion,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ترکیب‌ساز افکت‌ها",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            isPlaying -> "در حال اجرای زنجیره ($itemCount بخش)…"
                            itemCount > 0 -> "$itemCount بخش آماده در زنجیره · برای ویرایش لمس کنید"
                            else -> "چند افکت را پشت‌سرهم ترکیب و ذخیره کنید"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPlaying) LedAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (itemCount > 0) {
                    Surface(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onQuickPlayToggle),
                        shape = CircleShape,
                        color = if (isPlaying) LedAmber else LedCyan.copy(alpha = 0.2f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "توقف ترکیب" else "اجرای ترکیب",
                                tint = if (isPlaying) Color(0xFF1F1200) else LedCyan,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "بستن ترکیب‌ساز" else "باز کردن ترکیب‌ساز",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionLabelRow(
    title: String,
    count: Int,
    accent: Color,
    icon: ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp, start = 2.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(17.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Surface(
            shape = RoundedCornerShape(99.dp),
            color = accent.copy(alpha = 0.16f)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accent,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun EffectsEmptyStateCard(
    isNoCustomYet: Boolean,
    hasActiveFilter: Boolean,
    onResetFilter: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(LedCyan.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isNoCustomYet) Icons.Rounded.Tune else Icons.Rounded.Search,
                    contentDescription = null,
                    tint = LedCyan,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isNoCustomYet) "هنوز افکت شخصی نساخته‌اید"
                else "افکتی با این مشخصات پیدا نشد",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isNoCustomYet) "از تب «شخصی‌سازی» در پایین صفحه، ریتم دلخواه خود را بسازید و ذخیره کنید."
                else "عبارت جست‌وجو یا دسته‌بندی انتخاب‌شده را تغییر دهید.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (hasActiveFilter) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onResetFilter) {
                    Text("پاک کردن فیلتر و جست‌وجو")
                }
            }
        }
    }
}

private fun formatEffectDuration(ms: Int): String {
    return if (ms < 1000) "${ms}ms"
    else String.format("%.1fs", ms / 1000f)
}

@Composable
private fun EffectCard(
    effect: LightEffect,
    isActive: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val activeAccent = LedCyan
    val borderColor by animateColorAsState(
        targetValue = if (isActive) activeAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
        animationSpec = tween(160),
        label = "fxBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isActive) activeAccent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
        animationSpec = tween(160),
        label = "fxBg"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onToggle)
            .testTag("effect_card_${effect.name}"),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            if (isActive) activeAccent else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = if (isActive) "توقف" else "اجرا",
                        tint = if (isActive) Color(0xFF04131C) else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(11.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = effect.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!effect.subtitle.isNullOrBlank()) {
                        Text(
                            text = effect.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = effect.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isActive) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${effect.steps.size} مرحله",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatEffectDuration(effect.totalDurationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_effect_${effect.name}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "ویرایش در سازنده",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }

                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_effect_${effect.name}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "حذف افکت",
                            tint = StatusOffline,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(9.dp))
            MiniTimelineStrip(steps = effect.steps)
        }
    }
}

/**
 * Dual-track optical LED timeline visualizer:
 * Top track = Left channel (Cyan), Bottom track = Right channel (Amber).
 * Makes alternating, dual-flash, and strobe rhythms immediately readable at a glance.
 */
@Composable
fun MiniTimelineStrip(
    steps: List<EffectStep>,
    modifier: Modifier = Modifier,
    maxSegments: Int = 24
) {
    val isDark = LocalIsDarkCockpit.current
    val trackBg = if (isDark) Color(0xFF070A11) else Color(0xFFE3EAF4)
    val inactiveSegment = if (isDark) Color(0xFF1A2333) else Color(0xFFCFD9E8)

    val displaySteps = remember(steps, maxSegments) {
        if (steps.size <= maxSegments) steps
        else {
            val stride = steps.size.toFloat() / maxSegments
            List(maxSegments) { idx -> steps[(idx * stride).toInt().coerceIn(steps.indices)] }
        }
    }
    val total = displaySteps.sumOf { it.clampedDuration() }.coerceAtLeast(1)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(trackBg)
                .padding(horizontal = 3.dp, vertical = 3.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Channel 0 (Left · Cyan) Track
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                displaySteps.forEach { step ->
                    val weight = (step.clampedDuration().toFloat() / total.toFloat()).coerceAtLeast(0.04f)
                    Box(
                        modifier = Modifier
                            .weight(weight)
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (step.ch0) LedCyan else inactiveSegment)
                    )
                }
            }
            // Channel 1 (Right · Amber) Track
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                displaySteps.forEach { step ->
                    val weight = (step.clampedDuration().toFloat() / total.toFloat()).coerceAtLeast(0.04f)
                    Box(
                        modifier = Modifier
                            .weight(weight)
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (step.ch1) LedAmber else inactiveSegment)
                    )
                }
            }
        }
    }
}
