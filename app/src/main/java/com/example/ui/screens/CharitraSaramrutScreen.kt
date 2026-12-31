package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.text.style.TextAlign
import com.example.data.Texts
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.ui.platform.LocalContext
import com.example.data.BookmarkManager
import kotlinx.coroutines.launch
import com.example.ui.Screen
import com.example.utils.ParayanManager
import com.example.utils.ReadingPosition
import com.example.utils.SettingsManager
import com.example.ui.components.FontSettingsBottomSheet
import com.example.ui.components.ListenBar
import com.example.ui.components.spokenPassage
import com.example.utils.ReadAloud
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharitraSaramrutScreen(navController: NavController) {
    val marathiNumbers = listOf(
        "१", "२", "३", "४", "५", "६", "७", "८", "९", "१०", 
        "११", "१२", "१३", "१४", "१५", "१६", "१७", "१८", "१९", "२०", "२१"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("श्री स्वामी चरित्र सारामृत") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "मागे जा")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "श्री स्वामी चरित्र सारामृत",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "एकूण २१ अध्याय",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                    )
                }
            }

            items(marathiNumbers.size) { index ->
                val adhyayNum = marathiNumbers[index]
                AdhyayCard(
                    title = "अध्याय $adhyayNum",
                    onClick = { navController.navigate("charitra_reading/$index") }
                )
            }
        }
    }
}

@Composable
fun AdhyayCard(title: String, onClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharitraReadingScreen(navController: NavController, adhyayIndex: Int, stanza: Int? = null) {
    val marathiNumbers = listOf(
        "१", "२", "३", "४", "५", "६", "७", "८", "९", "१०", 
        "११", "१२", "१३", "१४", "१५", "१६", "१७", "१८", "१९", "२०", "२१"
    )
    val title = if (adhyayIndex in marathiNumbers.indices) {
        "अध्याय ${marathiNumbers[adhyayIndex]}"
    } else {
        "अध्याय"
    }

    val context = LocalContext.current
    val bookmarkManager = remember { BookmarkManager(context) }
    val bookmarkedAdhyays by bookmarkManager.bookmarkedAdhyaysFlow.collectAsState(initial = emptySet())
    val isBookmarked = bookmarkedAdhyays.contains(adhyayIndex)
    val coroutineScope = rememberCoroutineScope()

    val settingsManager = remember { SettingsManager.getInstance(context) }
    val fontSize by settingsManager.fontSize.collectAsState()
    val isBold by settingsManager.isBold.collectAsState()

    var showFontSettings by remember { mutableStateOf(false) }

    val lastChapter = Texts.CHAPTER_COUNT - 1
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = remember {
            // The list starts with a spacer, so a stanza's place in the list is one more than its index.
            stanza?.plus(1) ?: settingsManager.readingPosition.value?.takeIf { it.chapter == adhyayIndex }?.item ?: 0
        }
    )
    val readAloud = viewModel<ReadAloud>()
    val listening by readAloud.state.collectAsState()
    val spoken = listening.current
    val dragged by listState.interactionSource.collectIsDraggedAsState()
    // A look at one verse, from the thought of the day, only counts as reading once the reader goes on.
    var reading by rememberSaveable { mutableStateOf(stanza == null) }
    if (dragged || spoken != null) reading = true
    // While a chapter is heard, its place is the verse being read, although its end may already be on the screen.
    // That also holds when it is paused, until the reader scrolls on.
    val listenPlaces by settingsManager.listenPlaces.collectAsState()
    var scrolled by remember { mutableStateOf(false) }
    LaunchedEffect(spoken) { if (spoken != null) scrolled = false }
    LaunchedEffect(dragged) { if (dragged) scrolled = true }
    val parayan = remember { ParayanManager.getInstance(context) }
    LaunchedEffect(adhyayIndex, reading) {
        if (!reading) return@LaunchedEffect
        snapshotFlow {
            val atEnd = listState.layoutInfo.totalItemsCount > 0 && !listState.canScrollForward
            val voice = if (scrolled) null else listening.current ?: listenPlaces[adhyayIndex]?.passage
            Triple(listState.firstVisibleItemIndex, atEnd, voice)
        }.collect { (item, atEnd, voice) ->
            if (voice != null) {
                if (listening.current != null && (voice > 0 || settingsManager.readingPosition.value?.chapter == adhyayIndex)) {
                    settingsManager.setReadingPosition(ReadingPosition(adhyayIndex, voice + 1))
                }
                return@collect
            }
            if (atEnd) parayan.setRead(adhyayIndex)
            when {
                atEnd -> settingsManager.setReadingPosition(
                    if (adhyayIndex < lastChapter) ReadingPosition(adhyayIndex + 1, 0) else null
                )
                // Just opening a chapter does not replace the place saved in another one.
                item > 1 || settingsManager.readingPosition.value?.chapter == adhyayIndex ->
                    settingsManager.setReadingPosition(ReadingPosition(adhyayIndex, item))
            }
        }
    }
    LaunchedEffect(spoken) { spoken?.let { listState.animateScrollToItem(it + 1) } }

    fun openChapter(index: Int) = navController.navigate("charitra_reading/$index") {
        popUpTo(Screen.CharitraReading.route) { inclusive = true }
    }

    val stanzas = Texts.chapter(context, adhyayIndex)?.stanzas
        ?: listOf("सध्या हा अध्याय उपलब्ध नाही. लवकरच जोडला जाईल.", "॥ श्री स्वामी समर्थ ॥")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "मागे जा")
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        coroutineScope.launch { bookmarkManager.toggleBookmark(adhyayIndex) }
                    }) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (isBookmarked) "बुकमार्क काढा" else "बुकमार्क करा",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else LocalContentColor.current
                        )
                    }
                    IconButton(onClick = { showFontSettings = true }) {
                        Icon(imageVector = Icons.Default.FormatSize, contentDescription = "अक्षर मांडणी")
                    }
                }
            )
        },
        bottomBar = {
            ListenBar(readAloud, stanzas, chapter = adhyayIndex, startAt = {
                // Begin at the verse on the screen, or from the top once the chapter has been read.
                if (listState.canScrollForward) listState.firstVisibleItemIndex - 1 else 0
            })
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
            items(stanzas.size) { i ->
                Text(
                    text = stanzas[i],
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
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (adhyayIndex > 0) {
                        OutlinedButton(
                            onClick = { openChapter(adhyayIndex - 1) },
                            modifier = Modifier.weight(1f).heightIn(min = 56.dp)
                        ) { Text("मागील अध्याय", textAlign = TextAlign.Center) }
                    }
                    if (adhyayIndex < lastChapter) {
                        Button(
                            onClick = { openChapter(adhyayIndex + 1) },
                            modifier = Modifier.weight(1f).heightIn(min = 56.dp)
                        ) { Text("पुढील अध्याय", textAlign = TextAlign.Center) }
                    }
                }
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
