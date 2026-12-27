package com.xmusic.player

import android.Manifest
import android.content.ContentUris
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Black = Color(0xFF000000)
private val Panel = Color(0xFF101010)
private val Raised = Color(0xFF191919)
private val Lime = Color(0xFFC8F169)
private val Muted = Color(0xFF929292)

data class Track(val id: Long, val title: String, val artist: String, val uri: String, val duration: Long)

class MainActivity : ComponentActivity() {
    private lateinit var player: ExoPlayer
    private var permissionGranted by mutableStateOf(false)
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionGranted = granted
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()
        val readPermission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
        permissionGranted = ContextCompat.checkSelfPermission(this, readPermission) == PackageManager.PERMISSION_GRANTED
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Black, surface = Panel, primary = Lime, onPrimary = Black, onBackground = Color.White, onSurface = Color.White)) {
                XMusicApp(
                    hasPermission = permissionGranted,
                    requestPermission = { permission.launch(readPermission) },
                    loadTracks = { queryTracks() },
                    player = player
                )
            }
        }
    }

    private suspend fun queryTracks(): List<Track> = withContext(Dispatchers.IO) {
        val result = mutableListOf<Track>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST, MediaStore.Audio.Media.DURATION)
        contentResolver.query(collection, projection, "${MediaStore.Audio.Media.IS_MUSIC} != 0", null, "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC")?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                result += Track(id, cursor.getString(titleCol) ?: "Unknown title", cursor.getString(artistCol) ?: "Unknown artist", ContentUris.withAppendedId(collection, id).toString(), cursor.getLong(durationCol))
            }
        }
        result
    }

    override fun onDestroy() { player.release(); super.onDestroy() }
}

@Composable
private fun XMusicApp(hasPermission: Boolean, requestPermission: () -> Unit, loadTracks: suspend () -> List<Track>, player: ExoPlayer) {
    var tracks by remember { mutableStateOf(emptyList<Track>()) }
    var selected by remember { mutableStateOf<Track?>(null) }
    var playing by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf("Home") }
    LaunchedEffect(hasPermission) { if (hasPermission) tracks = loadTracks() }
    Scaffold(containerColor = Black, bottomBar = {
        NavigationBar(containerColor = Black, contentColor = Color.White) {
            listOf("Home", "Search", "Library").forEach { name ->
                NavigationBarItem(selected = tab == name, onClick = { tab = name }, icon = {
                    Icon(when(name) { "Home" -> Icons.Rounded.Home; "Search" -> Icons.Rounded.Search; else -> Icons.Rounded.LibraryMusic }, null)
                }, label = { Text(name) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Lime, selectedTextColor = Lime, indicatorColor = Raised, unselectedIconColor = Muted, unselectedTextColor = Muted))
            }
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().background(Black).padding(padding).padding(horizontal = 20.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 26.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("X MUSIC", color = Lime, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text(if (tab == "Home") "Your sound." else tab, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = { if (hasPermission) tracks = emptyList() }) { Icon(Icons.Rounded.Equalizer, null, tint = Lime) }
            }
            when {
                !hasPermission -> Column(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.LibraryMusic, null, tint = Lime, modifier = Modifier.size(54.dp))
                    Spacer(Modifier.height(18.dp))
                    Text("Your music, uninterrupted.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Allow audio access to scan music stored on this device.", color = Muted)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = requestPermission, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Black)) { Text("Allow music access") }
                }
                tab == "Search" -> Text("Search your collection", color = Muted)
                tab == "Library" && tracks.isEmpty() -> Text("Your library is empty", color = Muted)
                else -> {
                    Text("ON YOUR DEVICE", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    if (tracks.isEmpty()) Text("No music found yet.", color = Muted)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(tracks, key = { it.id }) { track ->
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable {
                                selected = track
                                player.setMediaItem(MediaItem.fromUri(track.uri))
                                player.prepare()
                                player.play()
                                playing = true
                            }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(Raised), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.MusicNote, null, tint = Lime, modifier = Modifier.size(24.dp))
                                }
                                Column(Modifier.weight(1f).padding(start = 13.dp)) {
                                    Text(track.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(track.artist, color = Muted, fontSize = 12.sp, maxLines = 1)
                                }
                                if (selected?.id == track.id) Icon(Icons.Rounded.GraphicEq, null, tint = Lime)
                                else IconButton(onClick = { selected = track; player.setMediaItem(MediaItem.fromUri(track.uri)); player.prepare(); player.play(); playing = true }) { Icon(Icons.Rounded.PlayArrow, null, tint = Color.White) }
                            }
                        }
                    }
                }
            }
            selected?.let { track ->
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(Raised), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Album, null, tint = Lime) }
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        Text(track.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(track.artist, color = Muted, fontSize = 11.sp)
                    }
                    IconButton(onClick = { if (player.isPlaying) { player.pause(); playing = false } else { player.play(); playing = true } }) {
                        Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Lime)
                    }
                }
            }
        }
    }
}
