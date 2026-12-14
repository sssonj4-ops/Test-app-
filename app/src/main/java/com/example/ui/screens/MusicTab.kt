package com.example.ui.screens

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.MusicPlaybackState
import com.example.model.AudioTrackItem
import com.example.model.MusicPlaylist
import com.example.model.MusicSettings
import com.example.ui.theme.LedAmber
import com.example.ui.theme.LedAmberBright
import com.example.ui.theme.LedCyan
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.StageChassisFill
import com.example.ui.theme.StatusOffline

@Composable
fun MusicTab(
    playlists: List<MusicPlaylist>,
    activePlaylistId: Long,
    playlist: List<AudioTrackItem>,
    activeTrackIndex: Int,
    searchQuery: String,
    playbackState: MusicPlaybackState,
    musicSettings: MusicSettings,
    hasAudioPermission: Boolean,
    onPermissionResult: (Boolean) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onSelectPlaylist: (Long) -> Unit,
    onRenamePlaylist: (Long, String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onClearPlaylist: () -> Unit,
    onPickFiles: (List<android.net.Uri>) -> Unit,
    onPickFolder: (android.net.Uri) -> Unit,
    onRestoreDemoBeats: () -> Unit,
    onPlayTrack: (Int) -> Unit,
    onRemoveTrack: (Int) -> Unit,
    onMoveTrack: (Int, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlayShuffle: () -> Unit,
    onSeek: (Long) -> Unit,
    onSearchChange: (String) -> Unit,
    onUpdateSettings: ((MusicSettings) -> MusicSettings) -> Unit
) {
    val context = LocalContext.current
    var showAdvanced by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showRenamePlaylistDialog by remember { mutableStateOf(false) }
    var showDeletePlaylistDialog by remember { mutableStateOf(false) }

    val activePlaylistObj = playlists.firstOrNull { it.id == activePlaylistId }
    val isUserPlaylist = activePlaylistObj != null && !activePlaylistObj.isDemoPlaylist

    val audioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = onPermissionResult
    )

    val multiFilesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
        onResult = { uris ->
            if (uris.isNotEmpty()) {
                uris.forEach { uri ->
                    runCatching {
                        context.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }
                }
                onPickFiles(uris)
            }
        }
    )

    val folderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
        onResult = { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                onPickFolder(uri)
            }
        }
    )

    val filteredTracks = remember(playlist, searchQuery) {
        val q = searchQuery.trim().lowercase()
        playlist.mapIndexedNotNull { idx, item ->
            if (q.isEmpty() || item.title.lowercase().contains(q)) idx to item else null
        }
    }

    val activeTitle = playlist.getOrNull(activeTrackIndex)?.title ?: "آهنگی در حال پخش نیست"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Optional Live FFT Permission Banner
        if (!hasAudioPermission) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = LedCyan.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, LedCyan.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(LedCyan.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = null,
                                tint = LedCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تحلیل زنده طیف صوتی (FFT)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "برای واکنش دقیق فرکانسی به آهنگ‌های گوشی دسترسی صدا را فعال کنید.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = { audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                            modifier = Modifier.testTag("grant_audio_permission_button")
                        ) {
                            Text("فعال‌سازی", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Unified Luxury Car Audio Deck (Spectrum + Now Playing + Transport)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = StageChassisFill,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            LedAmber.copy(alpha = if (playbackState.isPlaying) 0.65f else 0.25f),
                            Color(0xFF233046),
                            LedCyan.copy(alpha = if (playbackState.isPlaying) 0.65f else 0.25f)
                        )
                    )
                ),
                shadowElevation = 6.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(LedCyan.copy(alpha = 0.25f), LedAmber.copy(alpha = 0.25f))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = if (playbackState.isPlaying) LedAmber else LedCyan,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF1F5F9),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (musicSettings.stereoMode) "استریو چپ / راست" else "بم (چپ) · زیر (راست)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = (if (playbackState.isPlaying) LedAmber else LedCyan).copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = if (playbackState.isPlaying) "در حال پخش" else "آماده",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (playbackState.isPlaying) LedAmber else LedCyan,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live Dual-Band Spectrum Canvas with peak caps
                    SpectrumBarCanvas(
                        bars = playbackState.spectrumBars,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val duration = playbackState.durationMs.coerceAtLeast(1L)
                    val pos = playbackState.currentPositionMs.coerceIn(0L, duration)
                    Slider(
                        value = pos.toFloat(),
                        onValueChange = { onSeek(it.toLong()) },
                        valueRange = 0f..duration.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = LedAmber,
                            activeTrackColor = LedAmber,
                            inactiveTrackColor = Color(0xFF1F2A3E)
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatTime(pos),
                            fontFamily = SpaceGroteskFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                        Text(
                            text = formatTime(playbackState.durationMs),
                            fontFamily = SpaceGroteskFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Ergonomic Transport Hub
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onUpdateSettings { it.copy(shuffle = !it.shuffle) } },
                            modifier = Modifier.testTag("music_shuffle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = "پخش تصادفی",
                                tint = if (musicSettings.shuffle) LedCyan else Color(0xFF64748B)
                            )
                        }
                        IconButton(
                            onClick = onNextTrack,
                            modifier = Modifier.testTag("music_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "بعدی",
                                tint = Color(0xFFE2E8F0)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(LedAmber, LedAmberBright)))
                                .clickable(onClick = onTogglePlayPause)
                                .testTag("music_play_pause_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playbackState.isPlaying) "توقف" else "پخش",
                                tint = Color(0xFF1A1000),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        IconButton(
                            onClick = onPrevTrack,
                            modifier = Modifier.testTag("music_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "قبلی",
                                tint = Color(0xFFE2E8F0)
                            )
                        }
                        IconButton(
                            onClick = { onUpdateSettings { it.copy(repeatAll = !it.repeatAll) } },
                            modifier = Modifier.testTag("music_repeat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = "تکرار لیست",
                                tint = if (musicSettings.repeatAll) LedAmber else Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }

        // Sensitivity & Stereo Calibration Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("حساسیت ریتم نور", style = MaterialTheme.typography.titleSmall)
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = LedAmber.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "${musicSettings.sensitivity}%",
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                                color = LedAmber,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Slider(
                        value = musicSettings.sensitivity.toFloat(),
                        onValueChange = { v -> onUpdateSettings { it.copy(sensitivity = v.toInt()) } },
                        valueRange = 10f..100f,
                        colors = SliderDefaults.colors(thumbColor = LedAmber, activeTrackColor = LedAmber),
                        modifier = Modifier.testTag("sensitivity_slider")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showAdvanced = !showAdvanced }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = LedCyan,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تنظیمات پیشرفته استریو", style = MaterialTheme.typography.labelLarge)
                        }
                        Icon(
                            imageVector = if (showAdvanced) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(visible = showAdvanced) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("حالت استریو چپ و راست", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "چراغ هر سمت با صدای همان سمت آهنگ واکنش نشان می‌دهد.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = musicSettings.stereoMode,
                                    onCheckedChange = { c -> onUpdateSettings { it.copy(stereoMode = c) } },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = LedAmber)
                                )
                            }

                            if (musicSettings.stereoMode) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("شدت جداسازی استریو", style = MaterialTheme.typography.labelMedium)
                                    Text(
                                        text = "${musicSettings.separation}%",
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = LedCyan
                                    )
                                }
                                Slider(
                                    value = musicSettings.separation.toFloat(),
                                    onValueChange = { v -> onUpdateSettings { it.copy(separation = v.toInt()) } },
                                    valueRange = 0f..100f
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("جابه‌جایی کانال استریو", style = MaterialTheme.typography.bodyMedium)
                                    Switch(
                                        checked = musicSettings.swapChannels,
                                        onCheckedChange = { c -> onUpdateSettings { it.copy(swapChannels = c) } },
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = LedCyan)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Playlists & Media Sources Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.QueueMusic,
                                contentDescription = null,
                                tint = LedAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("پلی‌لیست‌ها", style = MaterialTheme.typography.titleSmall)
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { showCreatePlaylistDialog = true }
                                .testTag("create_playlist_button"),
                            shape = RoundedCornerShape(99.dp),
                            color = LedCyan.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = LedCyan, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "پلی‌لیست جدید",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = LedCyan
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(playlists, key = { it.id }) { pl ->
                            val selected = pl.id == activePlaylistId
                            val accent = if (pl.isDemoPlaylist) LedCyan else LedAmber
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .clickable { onSelectPlaylist(pl.id) }
                                    .testTag("playlist_chip_${pl.id}"),
                                shape = RoundedCornerShape(99.dp),
                                color = if (selected) accent.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) accent.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                )
                            ) {
                                Text(
                                    text = "${pl.name} (${pl.tracks.size})",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    if (isUserPlaylist) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TextButton(
                                onClick = { showRenamePlaylistDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.testTag("rename_playlist_button")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تغییر نام", style = MaterialTheme.typography.labelSmall)
                            }
                            if (playlist.isNotEmpty()) {
                                TextButton(
                                    onClick = onClearPlaylist,
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.testTag("clear_playlist_button")
                                ) {
                                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("خالی کردن", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            TextButton(
                                onClick = { showDeletePlaylistDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.textButtonColors(contentColor = StatusOffline),
                                modifier = Modifier.testTag("delete_playlist_button")
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("حذف", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { folderLauncher.launch(null) },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("pick_folder_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("افزودن پوشه", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { multiFilesLauncher.launch(arrayOf("audio/*")) },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("pick_audio_files_button"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("افزودن آهنگ", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }

                    if (!isUserPlaylist && playlist.isEmpty()) {
                        TextButton(
                            onClick = onRestoreDemoBeats,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("load_demo_beats_button")
                        ) {
                            Text("بازگردانی بیت‌های آماده تست")
                        }
                    }
                }
            }
        }

        // Tracklist Header + Search
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${activePlaylistObj?.name ?: "لیست پخش"} (${playlist.size})",
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        TextButton(onClick = onPlayAll) { Text("پخش همه", style = MaterialTheme.typography.labelSmall) }
                        TextButton(onClick = onPlayShuffle) { Text("تصادفی", style = MaterialTheme.typography.labelSmall) }
                    }
                }
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("جستجوی آهنگ…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(19.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("music_search_input")
                )
            }
        }

        if (filteredTracks.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (playlist.isEmpty()) {
                            "این پلی‌لیست خالی است. با دکمه‌های «افزودن آهنگ» یا «افزودن پوشه» موزیک اضافه کنید."
                        } else {
                            "آهنگی مطابق جستجو پیدا نشد."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            itemsIndexed(filteredTracks, key = { _, pair -> "${pair.first}_${pair.second.id}" }) { _, (origIdx, track) ->
                val isCurrent = origIdx == activeTrackIndex
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(15.dp))
                        .clickable { onPlayTrack(origIdx) }
                        .testTag("track_item_$origIdx"),
                    shape = RoundedCornerShape(15.dp),
                    color = if (isCurrent) LedAmber.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (isCurrent) 1.3.dp else 1.dp,
                        if (isCurrent) LedAmber else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isCurrent) LedAmber.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isCurrent && playbackState.isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = if (isCurrent) LedAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (track.isBuiltInDemo) {
                                Text(
                                    text = "بیت آماده تست",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LedCyan
                                )
                            }
                        }

                        if (isUserPlaylist && searchQuery.isBlank()) {
                            IconButton(
                                onClick = { onMoveTrack(origIdx, -1) },
                                enabled = origIdx > 0,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("move_track_up_$origIdx")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = "انتقال به بالا",
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            IconButton(
                                onClick = { onMoveTrack(origIdx, 1) },
                                enabled = origIdx < playlist.lastIndex,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("move_track_down_$origIdx")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = "انتقال به پایین",
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { onRemoveTrack(origIdx) },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("remove_track_$origIdx")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "حذف آهنگ از پلی‌لیست",
                                tint = StatusOffline,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (showCreatePlaylistDialog) {
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = { Text("ساخت پلی‌لیست جدید") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("نام پلی‌لیست") },
                    placeholder = { Text("مثلاً آهنگ‌های شبانه") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_playlist_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onCreatePlaylist(newName)
                            showCreatePlaylistDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_create_playlist_button")
                ) {
                    Text("ساختن")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }

    if (showRenamePlaylistDialog && activePlaylistObj != null) {
        var editedName by remember(activePlaylistObj.id) { mutableStateOf(activePlaylistObj.name) }
        AlertDialog(
            onDismissRequest = { showRenamePlaylistDialog = false },
            title = { Text("تغییر نام پلی‌لیست") },
            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    label = { Text("نام جدید") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (editedName.isNotBlank()) {
                        onRenamePlaylist(activePlaylistObj.id, editedName)
                        showRenamePlaylistDialog = false
                    }
                }) {
                    Text("ذخیره")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenamePlaylistDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }

    if (showDeletePlaylistDialog && activePlaylistObj != null) {
        AlertDialog(
            onDismissRequest = { showDeletePlaylistDialog = false },
            title = { Text("حذف پلی‌لیست") },
            text = { Text("آیا مطمئن هستید که می‌خواهید پلی‌لیست «${activePlaylistObj.name}» را حذف کنید؟ (فایل‌های اصلی روی گوشی پاک نمی‌شوند)") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePlaylist(activePlaylistObj.id)
                        showDeletePlaylistDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusOffline)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeletePlaylistDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun SpectrumBarCanvas(bars: List<Float>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val count = bars.size.coerceAtLeast(1)
        val gap = 5f
        val barW = ((size.width - gap * (count - 1)) / count).coerceAtLeast(3f)
        val baselineY = size.height * 0.88f

        // Subtle baseline glow
        drawLine(
            color = Color(0xFF1E293B),
            start = Offset(0f, baselineY),
            end = Offset(size.width, baselineY),
            strokeWidth = 1.2f
        )

        bars.forEachIndexed { idx, value ->
            val v = value.coerceIn(0.06f, 1f)
            val h = (baselineY * v).coerceAtLeast(4f)
            val x = idx * (barW + gap)
            val y = baselineY - h
            val color = if (idx < count / 2) LedCyan else LedAmber

            // Main bar
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(color, color.copy(alpha = 0.25f)),
                    startY = y,
                    endY = baselineY
                ),
                topLeft = Offset(x, y),
                size = Size(barW, h),
                cornerRadius = CornerRadius(5f, 5f)
            )
            // Bright optical cap
            drawRoundRect(
                color = Color.White.copy(alpha = 0.75f * v),
                topLeft = Offset(x, y),
                size = Size(barW, 2.5f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            // Subtle glass reflection below baseline
            val refH = (h * 0.16f).coerceAtMost(size.height - baselineY - 1f).coerceAtLeast(1f)
            drawRoundRect(
                color = color.copy(alpha = 0.18f),
                topLeft = Offset(x, baselineY + 2f),
                size = Size(barW, refH),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
    }
}

private fun formatTime(ms: Long): String {
    val sec = (ms / 1000L).coerceAtLeast(0L)
    val m = sec / 60L
    val s = sec % 60L
    return "%02d:%02d".format(m, s)
}
