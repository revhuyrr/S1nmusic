package com.sinnersmusic.app

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF0A0710)
private val Violet = Color(0xFFBBA0FF)
private val Rose = Color(0xFFFF9EC8)
private val Glass = Color(0x16FFFFFF)
private val Muted = Color(0xFFAAA5B4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Night) {
                    SinnersMusicScreen()
                }
            }
        }
    }
}

@Composable
private fun SinnersMusicScreen() {
    val context = LocalContext.current
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var trackName by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var isPreparing by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf(false) }

    DisposableEffect(mediaPlayer) {
        onDispose { mediaPlayer?.release() }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            val name = context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            } ?: "Untitled track"

            mediaPlayer?.release()
            trackName = name.substringBeforeLast('.', name)
            playbackError = false
            isPreparing = true
            isPlaying = false
            mediaPlayer = runCatching {
                MediaPlayer().apply {
                    setDataSource(context, uri)
                    setOnPreparedListener { player ->
                        isPreparing = false
                        isPlaying = true
                        player.start()
                    }
                    setOnCompletionListener {
                        isPlaying = false
                    }
                    setOnErrorListener { _, _, _ ->
                        isPreparing = false
                        isPlaying = false
                        playbackError = true
                        true
                    }
                    prepareAsync()
                }
            }.getOrElse {
                isPreparing = false
                playbackError = true
                null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF21132E), Night, Color(0xFF08070B)),
                ),
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp),
    ) {
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "Sinners Music metallic ghost logo",
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SINNERS",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp,
                )
                Text(
                    text = "M U S I C",
                    color = Violet,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 13.dp, vertical = 8.dp),
            ) {
                Text("Y2K / GLASS", color = Color(0xFFE5DDF2), fontSize = 10.sp, letterSpacing = 1.sp)
            }
        }

        Spacer(Modifier.height(32.dp))
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            corner = 30.dp,
            tint = Brush.linearGradient(
                listOf(Color(0x665B3B7F), Color(0x22201B2C), Color(0x33472D51)),
            ),
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text("YOUR MUSIC. YOUR RULES.", color = Rose, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Spacer(Modifier.height(11.dp))
                Text("A little dark.\nA lot of feeling.", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 35.sp)
                Spacer(Modifier.height(9.dp))
                Text("Bring your own tracks and let the night play.", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Violet, contentColor = Night),
                ) {
                    Text("＋  ADD YOUR MUSIC", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Column(modifier = Modifier.weight(1f)) {
                Text("YOUR LIBRARY", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("LOCAL AUDIO · PRIVATE BY DESIGN", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
            }
            Text(if (trackName == null) "0 TRACKS" else "1 TRACK", color = Violet, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(15.dp))
        GlassCard(Modifier.fillMaxWidth(), corner = 24.dp) {
            if (trackName == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { audioPicker.launch(arrayOf("audio/*")) }
                        .padding(17.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GhostMark()
                    Spacer(Modifier.width(15.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Your next favorite starts here", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("Tap to choose an audio file", color = Muted, fontSize = 12.sp)
                    }
                    Text("＋", color = Violet, fontSize = 22.sp)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(17.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GhostMark()
                    Spacer(Modifier.width(15.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(trackName!!, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(4.dp))
                        Text("ON THIS DEVICE", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                    }
                    Text(if (isPreparing) "…" else if (isPlaying) "Ⅱ" else "▶", color = Violet, fontSize = 20.sp, modifier = Modifier.clickable {
                        val player = mediaPlayer
                        if (player != null && !isPreparing) {
                            runCatching {
                                if (isPlaying) player.pause() else player.start()
                                isPlaying = !isPlaying
                            }.onFailure { playbackError = true }
                        }
                    }.padding(8.dp))
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            corner = 26.dp,
            tint = Brush.linearGradient(listOf(Color(0x332D2040), Color(0x16121620))),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(17.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF9A7BC6), Color(0xFF3D2A59)))),
                    contentAlignment = Alignment.Center,
                ) { Text("◉", color = Color.White, fontSize = 23.sp) }
                Spacer(Modifier.width(13.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("NOW PLAYING", color = Rose, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(trackName ?: "Choose a track", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    text = if (isPreparing) "…" else if (isPlaying) "Ⅱ" else "▶",
                    color = Color.White,
                    fontSize = 19.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable {
                            val player = mediaPlayer
                            if (player != null && !isPreparing) {
                                runCatching {
                                    if (isPlaying) player.pause() else player.start()
                                    isPlaying = !isPlaying
                                }.onFailure { playbackError = true }
                            } else if (player == null) {
                                audioPicker.launch(arrayOf("audio/*"))
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
        if (playbackError) {
            Spacer(Modifier.height(10.dp))
            Text("This audio file could not be played. Try another file.", color = Rose, fontSize = 12.sp)
        }
        Spacer(Modifier.height(28.dp))
        Text("MADE FOR YOUR AFTER-HOURS", color = Color(0xFF716A79), fontSize = 9.sp, letterSpacing = 2.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    corner: androidx.compose.ui.unit.Dp,
    tint: Brush? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(corner),
        color = Glass,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier.background(
                tint ?: Brush.linearGradient(listOf(Color(0x1FFFFFFF), Color(0x0AFFFFFF))),
            ),
        ) { content() }
    }
}

@Composable
private fun GhostMark() {
    Box(
        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(17.dp))
            .background(Brush.linearGradient(listOf(Color(0xFFDFD7F2), Color(0xFF8E7CA9), Color(0xFF46364E)))),
        contentAlignment = Alignment.Center,
    ) {
        Text("◡", color = Color(0xFF241B2E), fontSize = 24.sp, fontWeight = FontWeight.Black)
    }
}
