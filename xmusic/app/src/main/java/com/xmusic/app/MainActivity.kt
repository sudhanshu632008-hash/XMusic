package com.xmusic.app

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.xmusic.app.data.LocalMusicRepository
import com.xmusic.app.data.Track
import com.xmusic.app.playback.PlaybackService
import com.xmusic.app.ui.components.TrackRow
import com.xmusic.app.ui.theme.XMusicTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { XMusicTheme { XMusicRoot() } }
    }
}

@Composable
private fun XMusicRoot() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val permissionName = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, permissionName) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasPermission = it
    }
    val repository = remember { LocalMusicRepository(context.applicationContext) }
    var tracks by remember { mutableStateOf(emptyList<Track>()) }
    var selected by remember { mutableStateOf<Track?>(null) }
    var activeTab by remember { mutableStateOf("Home") }
    var search by remember { mutableStateOf("") }
    var loadError by remember { mutableStateOf<String?>(null) }

    val token = remember { SessionToken(context, ComponentName(context, PlaybackService::class.java)) }
    val controllerFuture = remember { MediaController.Builder(context, token).buildAsync() }
    var controller by remember { mutableStateOf<MediaController?>(null) }

    DisposableEffect(controllerFuture) {
        controllerFuture.addListener(
            { runCatching { controller = controllerFuture.get() } },
            ContextCompat.getMainExecutor(context)
        )
        onDispose { MediaController.releaseFuture(controllerFuture) }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            runCatching { withContext(Dispatchers.IO) { repository.loadTracks() } }
                .onSuccess { tracks = it; loadError = null }
                .onFailure { loadError = it.message ?: "Unable to read local audio." }
        }
    }

    val visibleTracks = remember(tracks, search, activeTab) {
        if (activeTab == "Search" && search.isNotBlank()) {
            tracks.filter { it.title.contains(search, true) || it.artist.contains(search, true) || it.album.contains(search, true) }
        } else tracks
    }

    Scaffold(
        containerColor = Color(0xFF000000),
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF08080A), tonalElevation = 0.dp) {
                listOf(
                    "Home" to Icons.Rounded.Home,
                    "Search" to Icons.Rounded.Search,
                    "Library" to Icons.Rounded.LibraryMusic,
                    "Settings" to Icons.Rounded.Settings
                ).forEach { (label, icon) ->
                    NavigationBarItem(
                        selected = activeTab == label,
                        onClick = { activeTab = label },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFC7F36B),
                            selectedTextColor = Color(0xFFC7F36B),
                            indicatorColor = Color(0xFF20251A),
                            unselectedIconColor = Color(0xFF777780),
                            unselectedTextColor = Color(0xFF777780)
                        )
                    )
                }
            }
        }
    ) { insets ->
        Column(
            Modifier.fillMaxSize().background(Color.Black).padding(insets).padding(horizontal = 20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 22.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("X / MUSIC", color = Color(0xFFC7F36B), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text(
                        when (activeTab) {
                            "Home" -> "Your sound."
                            "Search" -> "Find a track."
                            "Library" -> "Your library."
                            else -> "Make it yours."
                        },
                        color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = { if (hasPermission) tracks = emptyList(); activeTab = "Library" }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh library", tint = Color(0xFFC7F36B))
                }
            }

            AnimatedContent(targetState = activeTab, label = "main-tabs") { tab ->
                when {
                    !hasPermission -> Column(
                        Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.GraphicEq, null, tint = Color(0xFFC7F36B), modifier = Modifier.size(58.dp))
                        Spacer(Modifier.height(18.dp))
                        Text("Your music. Your space.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("Allow access to discover audio stored on this device.", color = Color(0xFF92929B))
                        Spacer(Modifier.height(20.dp))
                        Button(onClick = { permissionLauncher.launch(permissionName) }) {
                            Text("Allow audio access")
                        }
                    }
                    tab == "Settings" -> Column(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                        SettingsRow("Appearance", "AMOLED black")
                        SettingsRow("Playback", "Media3 audio engine")
                        SettingsRow("Library", "${tracks.size} local tracks")
                        SettingsRow("About X Music", "Independent native Android player")
                    }
                    else -> Column(Modifier.fillMaxSize()) {
                        if (tab == "Search") {
                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it },
                                modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
                                placeholder = { Text("Songs, artists, albums") },
                                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFC7F36B),
                                    unfocusedBorderColor = Color(0xFF303036),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )
                        } else {
                            Text(
                                if (tab == "Home") "ON YOUR DEVICE" else "ALL TRACKS",
                                color = Color(0xFF92929B), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                        when {
                            loadError != null -> Text(loadError!!, color = Color(0xFFFF8A80), modifier = Modifier.padding(12.dp))
                            visibleTracks.isEmpty() -> Text(
                                if (tab == "Search" && search.isNotBlank()) "No matching tracks." else "No local music found yet.",
                                color = Color(0xFF92929B), modifier = Modifier.padding(vertical = 20.dp)
                            )
                            else -> LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                                contentPadding = PaddingValues(bottom = 12.dp)
                            ) {
                                items(visibleTracks, key = { it.id }) { track ->
                                    TrackRow(track) {
                                        selected = track
                                        controller?.let { player ->
                                            player.setMediaItem(MediaItem.fromUri(track.contentUri))
                                            player.prepare()
                                            player.play()
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            selected?.let { track ->
                Row(
                    Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 8.dp)
                        .clip(RoundedCornerShape(20.dp)).background(Color(0xFF151519)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(track.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(track.artist, color = Color(0xFF92929B), fontSize = 12.sp, maxLines = 1)
                    }
                    IconButton(onClick = {
                        controller?.let { player ->
                            if (player.isPlaying) player.pause() else player.play()
                        }
                    }) {
                        Icon(
                            if (controller?.isPlaying == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play or pause", tint = Color(0xFFC7F36B)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(title: String, detail: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Text(detail, color = Color(0xFF92929B), fontSize = 13.sp)
    }
    HorizontalDivider(color = Color(0xFF242429))
}
