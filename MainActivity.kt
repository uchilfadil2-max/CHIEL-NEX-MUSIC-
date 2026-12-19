package com.chielnex.musicplayer

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay
import java.util.Locale

private data class Track(val uri: Uri, val title: String)

class MainActivity : ComponentActivity() {
    private lateinit var player: ExoPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()
        setContent { PlayerScreen(player) }
    }

    override fun onStop() {
        super.onStop()
        if (::player.isInitialized) player.pause()
    }

    override fun onDestroy() {
        if (::player.isInitialized) player.release()
        super.onDestroy()
    }
}

@Composable
private fun PlayerScreen(player: ExoPlayer) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val tracks = remember { mutableStateListOf<Track>() }
    var index by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var favorite by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var volume by remember { mutableFloatStateOf(0.78f) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val name = context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val col = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (col >= 0 && c.moveToFirst()) c.getString(col) else null
            } ?: "Audio"
            tracks.add(Track(uri, name.substringBeforeLast('.', name)))
        }
        if (tracks.isNotEmpty() && player.mediaItemCount == 0) {
            playTrack(player, tracks, 0)
            index = 0
            playing = true
        }
    }

    LaunchedEffect(player) {
        while (true) {
            position = player.currentPosition.coerceAtLeast(0L)
            duration = player.duration.takeIf { it > 0 } ?: 0L
            playing = player.isPlaying
            delay(300)
        }
    }

    LaunchedEffect(volume) { player.volume = volume }

    val currentTitle = tracks.getOrNull(index)?.title ?: "PILIH LAGU"
    val progress = if (duration > 0) position.toFloat() / duration else 0f

    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.linearGradient(
                listOf(Color(0xFF263027), Color(0xFF101312), Color(0xFF24211B))
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clip(RoundedCornerShape(34.dp))
                .background(Color(0xE91A1B1B))
                .padding(horizontal = 22.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Cover placeholder; the player uses embedded artwork when available in the audio file.
            Box(
                modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF39453B), Color(0xFF171B19), Color(0xFF555044))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.MusicNote, null, tint = Color.White.copy(alpha = .82f),
                        modifier = Modifier.size(76.dp))
                    Text("CHIEL NEX", color = Color.White.copy(alpha = .88f),
                        fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("MUSIC PLAYER", color = Color.White.copy(alpha = .55f),
                        fontSize = 10.sp, letterSpacing = 2.sp)
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(currentTitle.uppercase(), color = Color.White, fontSize = 17.sp,
                        fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(5.dp))
                    Text("CHIEL NEX Esco", color = Color(0xFFB9B9B9), fontSize = 13.sp)
                }
                Icon(Icons.Default.Equalizer, null, tint = Color.White, modifier = Modifier.size(25.dp))
            }

            Spacer(Modifier.height(18.dp))
            Slider(
                value = progress.coerceIn(0f, 1f),
                onValueChange = { if (duration > 0) player.seekTo((it * duration).toLong()) },
                colors = SliderDefaults.colors(
                    thumbColor = Color.White, activeTrackColor = Color.White,
                    inactiveTrackColor = Color(0xFF555858)
                ),
                modifier = Modifier.height(20.dp)
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatTime(position), color = Color(0xFFBDBDBD), fontSize = 11.sp)
                Text("-${formatTime((duration - position).coerceAtLeast(0))}",
                    color = Color(0xFFBDBDBD), fontSize = 11.sp)
            }

            Spacer(Modifier.height(13.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { favorite = !favorite }) {
                    Icon(Icons.Default.Star, null,
                        tint = if (favorite) Color(0xFFFFD76A) else Color(0xFFAAAAAA),
                        modifier = Modifier.size(25.dp))
                }
                IconButton(onClick = {
                    if (tracks.isNotEmpty()) {
                        index = if (index > 0) index - 1 else tracks.lastIndex
                        playTrack(player, tracks, index); playing = true
                    }
                }) {
                    Icon(Icons.Default.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(38.dp))
                }
                IconButton(onClick = {
                    if (tracks.isEmpty()) picker.launch(arrayOf("audio/*"))
                    else if (player.isPlaying) { player.pause(); playing = false }
                    else { player.play(); playing = true }
                }, modifier = Modifier.size(58.dp)) {
                    Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, null,
                        tint = Color.White, modifier = Modifier.size(48.dp))
                }
                IconButton(onClick = {
                    if (tracks.isNotEmpty()) {
                        index = (index + 1) % tracks.size
                        playTrack(player, tracks, index); playing = true
                    }
                }) {
                    Icon(Icons.Default.SkipNext, null, tint = Color.White, modifier = Modifier.size(38.dp))
                }
                Spacer(Modifier.width(4.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VolumeDown, null, tint = Color(0xFFBDBDBD), modifier = Modifier.size(18.dp))
                Slider(
                    value = volume,
                    onValueChange = { volume = it },
                    modifier = Modifier.weight(1f).height(26.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White, activeTrackColor = Color.White,
                        inactiveTrackColor = Color(0xFF555858)
                    )
                )
                Icon(Icons.Default.VolumeUp, null, tint = Color(0xFFBDBDBD), modifier = Modifier.size(18.dp))
            }

            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Surface(color = Color(0xFF3A3B3B), shape = RoundedCornerShape(30.dp),
                    modifier = Modifier.clickable { picker.launch(arrayOf("audio/*")) }) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LibraryMusic, null, tint = Color.White, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("CHIEL NEX  •  PILIH LAGU", color = Color.White,
                            fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

private fun playTrack(player: ExoPlayer, tracks: List<Track>, index: Int) {
    val items = tracks.map { MediaItem.fromUri(it.uri) }
    player.setMediaItems(items, index, 0L)
    player.prepare()
    player.play()
}

private fun formatTime(ms: Long): String {
    val seconds = (ms / 1000).coerceAtLeast(0)
    return String.format(Locale.US, "%d:%02d", seconds / 60, seconds % 60)
}
