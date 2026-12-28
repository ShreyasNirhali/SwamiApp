package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.compose.ui.text.font.FontWeight
import com.example.data.Texts
import com.example.utils.SettingsManager
import com.example.utils.paragraphs
import com.example.ui.components.FontSettingsBottomSheet
import com.example.ui.components.ListenBar
import com.example.ui.components.spokenPassage
import com.example.utils.ReadAloud
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StotraReadingScreen(navController: NavController, stotraId: Int) {
    val context = LocalContext.current
    val stotra = Texts.stotras(context).find { it.id == stotraId }

    val settingsManager = remember { SettingsManager.getInstance(context) }
    val fontSize by settingsManager.fontSize.collectAsState()
    val isBold by settingsManager.isBold.collectAsState()

    var showFontSettings by remember { mutableStateOf(false) }

    if (stotra == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("स्तोत्र सापडले नाही")
        }
        return
    }

    val readAloud = viewModel<ReadAloud>()
    val spoken = readAloud.state.collectAsState().value.current
    val paragraphs = remember(stotra) { paragraphs(stotra.content) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stotra.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "मागे जा")
                    }
                },
                actions = {
                    IconButton(onClick = { showFontSettings = true }) {
                        Icon(imageVector = Icons.Default.FormatSize, contentDescription = "अक्षर मांडणी")
                    }
                }
            )
        },
        bottomBar = { ListenBar(readAloud, paragraphs) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stotra.title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = (fontSize + 4).sp,
                    lineHeight = ((fontSize + 4) * 1.4f).sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            paragraphs.forEachIndexed { i, paragraph ->
                Text(
                    text = paragraph,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = fontSize.sp,
                        lineHeight = (fontSize * 1.5f).sp,
                        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
                    ),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth().spokenPassage(spoken == i)
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))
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
