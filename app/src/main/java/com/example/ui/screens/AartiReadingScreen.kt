package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.example.data.Song
import com.example.data.Texts
import com.example.utils.SettingsManager
import com.example.utils.paragraphs
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.ui.components.FontSettingsBottomSheet
import com.example.ui.components.ListenBar
import com.example.ui.components.spokenPassage
import com.example.utils.ReadAloud
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AartiReadingScreen(navController: NavController, aartiId: Int) {
    val context = LocalContext.current
    val aarti = Texts.aartis(context).find { it.id == aartiId } ?: return

    val settingsManager = remember { SettingsManager.getInstance(context) }
    val fontSize by settingsManager.fontSize.collectAsState()
    val isBold by settingsManager.isBold.collectAsState()

    var showFontSettings by remember { mutableStateOf(false) }

    val readAloud = viewModel<ReadAloud>()
    val spoken = readAloud.state.collectAsState().value.current
    val paragraphs = remember(aarti) { paragraphs(aarti.content) }
    val listState = rememberLazyListState()
    // The list starts with the song button and a spacer, as one item.
    LaunchedEffect(spoken) { spoken?.let { listState.animateScrollToItem(it + 1) } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(aarti.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "मागे जा")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val sendIntent: Intent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "${aarti.title}\n\n${aarti.content}\n\n॥ श्री स्वामी समर्थ ॥")
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, null)
                        context.startActivity(shareIntent)
                    }) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "शेअर करा")
                    }
                    IconButton(onClick = { showFontSettings = true }) {
                        Icon(imageVector = Icons.Default.FormatSize, contentDescription = "अक्षर मांडणी")
                    }
                }
            )
        },
        bottomBar = { ListenBar(readAloud, paragraphs) }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item {
                aarti.song?.let { SongButton(it, Modifier.padding(top = 16.dp)) }
                Spacer(modifier = Modifier.height(24.dp))
            }
            items(paragraphs.size) { i ->
                Text(
                    text = paragraphs[i],
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = fontSize.sp,
                        lineHeight = (fontSize * 1.6f).sp,
                        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth().spokenPassage(spoken == i),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        FontSettingsBottomSheet(
            showSheet = showFontSettings,
            onDismiss = { showFontSettings = false },
            fontSize = fontSize,
            onFontSizeChange = { settingsManager.setFontSize(it) },
            isBold = isBold,
            onIsBoldChange = { settingsManager.setIsBold(it) }
        )
    }
}

/** Opens the sung version in YouTube, or in the browser when the phone has no YouTube app. */
@Composable
private fun SongButton(song: Song, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    OutlinedButton(
        onClick = {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, song.url.toUri()))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "YouTube उघडता आले नाही", Toast.LENGTH_LONG).show()
            }
        },
        modifier = modifier.fillMaxWidth().heightIn(min = 64.dp)
    ) {
        Icon(Icons.Default.MusicNote, contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("गायलेला मंत्र YouTube वर ऐका", style = MaterialTheme.typography.titleMedium)
            Text("${song.singer} · इंटरनेट लागेल", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
