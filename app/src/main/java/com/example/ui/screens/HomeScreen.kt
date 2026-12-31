package com.example.ui.screens

import android.content.Intent
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Info
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.R
import com.example.ui.Screen
import com.example.ui.theme.headerBrush
import com.example.utils.SettingsManager
import androidx.compose.foundation.Image
import com.example.data.BookmarkManager
import com.example.ui.components.SevaNiches
import com.example.ui.components.ThoughtLeaf
import com.example.ui.components.WhileListening
import com.example.utils.ReadAloud
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utils.ShareThought
import com.example.data.Texts
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val readAloud = viewModel<ReadAloud>()
    WhileListening(readAloud)
    val currentDate = SimpleDateFormat("dd MMM yyyy", Locale("mr", "IN")).format(Date())
    
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager.getInstance(context) }
    val darkMode by settingsManager.darkMode.collectAsState()
    val readingPosition by settingsManager.readingPosition.collectAsState()

    val today = rememberToday()

    val bookmarkManager = remember { BookmarkManager(context) }
    val bookmarkedAdhyays by bookmarkManager.bookmarkedAdhyaysFlow.collectAsState(initial = emptySet())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = if (darkMode) {
                        listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background)
                    } else {
                        listOf(
                            Color(0xFFFFF9EC), // Warm Ivory
                            Color(0xFFFFEAC0)  // Soft Golden Saffron
                        )
                    }
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = headerBrush(darkMode)
                )
                .statusBarsPadding()
                .padding(vertical = 16.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "श्री स्वामी समर्थ - भक्ती आणि आध्यात्मिक सेवा",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 48.dp)
            )
            IconButton(
                onClick = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "श्री स्वामी समर्थ - भक्ती आणि आध्यात्मिक सेवा\nhttps://play.google.com/store/apps/details?id=${context.packageName}"
                        )
                    }
                    context.startActivity(Intent.createChooser(sendIntent, null))
                },
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "ॲप शेअर करा",
                    tint = Color.White
                )
            }
            IconButton(
                onClick = { settingsManager.setDarkMode(!darkMode) },
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = if (darkMode) "रात्र वाचन बंद करा" else "रात्र वाचन सुरू करा",
                    tint = Color.White
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
        ) {
            // Bookmarked Adhyays Section
            if (bookmarkedAdhyays.isNotEmpty()) {
                item {
                    Text(
                        text = "बुकमार्क केलेले अध्याय",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(end = 16.dp)
                    ) {
                        items(bookmarkedAdhyays.sorted()) { adhyayIndex ->
                            BookmarkedAdhyayCard(
                                adhyayIndex = adhyayIndex,
                                onClick = { navController.navigate("charitra_reading/$adhyayIndex") }
                            )
                        }
                    }
                }
            } else {
                // Header (only show if no bookmarks, or keep it?) The user said "if needed remove swami wallpaper at home screen". 
                // Let's remove the big wallpaper as it takes too much space, or we can keep it when there are no bookmarks.
                item {
                    ModernHeader(currentDate = currentDate)
                }
            }

        item { SevaNiches(today) { navController.navigate(it.route) } }

        readingPosition?.let { position ->
            item {
                DashboardIconCard(
                    title = "वाचन सुरू ठेवा",
                    iconVector = Icons.AutoMirrored.Filled.MenuBook,
                    subtitle = Texts.chapterTitle(position.chapter) + ": " +
                        Texts.chapter(context, position.chapter)?.description.orEmpty()
                ) { navController.navigate("charitra_reading/${position.chapter}") }
            }
        }

        item {
            ThoughtLeaf(
                readAloud = readAloud,
                onOpen = { navController.navigate("charitra_reading/${it.chapter}?stanza=${it.stanza}") },
                onShare = { context.startActivity(ShareThought.intent(context, it)) }
            )
        }

        // Action Cards
        item { DashboardCard("श्री स्वामी चरित्र सारामृत", R.drawable.shree_swami_charitra_saramrut_icon, "एकूण २१ अध्याय") { navController.navigate(Screen.CharitraSaramrut.route) } }
        item { DashboardCard("स्वामी आरती संग्रह", R.drawable.aarti_sangrah_icon, "तारक मंत्र, आरत्या व प्रार्थना") { navController.navigate(Screen.AartiSangrah.route) } }
        item { DashboardCard("स्तोत्र आणि मंत्र", R.drawable.stotra_ani_mantra_sangrah_icon, "स्तवन, तारक मंत्र, स्तोत्र, अष्टक इत्यादी") { navController.navigate(Screen.StotraMantraSangrah.route) } }
        item { DashboardCard("पारायण पद्धती", R.drawable.parayan_padhhati_icon, "पारायण विधी") { navController.navigate(Screen.ParayanPaddhati.route) } }
        item { DashboardCard("जपमाळ", R.drawable.japamal_icon, "मनःशांतीसाठी") { navController.navigate(Screen.Japamala.route) } }
        item { DashboardCard("फलश्रुती", R.drawable.fulshruti_icon, "अध्याय वाचनाचे फायदे") { navController.navigate(Screen.Falshruti.route) } }
        item { DashboardCard("स्वामींविषयी माहिती", R.drawable.swamin_vishayi_mahiti_icon, "जीवनप्रवास, शिष्य, अक्कलकोट, वचने") { navController.navigate(Screen.SwaminVishayiMahiti.route) } }
        item { DashboardIconCard("आमच्याबद्दल", Icons.Default.Info, "माहिती") { navController.navigate(Screen.AboutUs.route) } }
    }
}
}

@Composable
fun DashboardIconCard(title: String, iconVector: androidx.compose.ui.graphics.vector.ImageVector, subtitle: String? = null, onClick: () -> Unit) {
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
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = title,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (subtitle != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
            )
        }
    }
}
    



@Composable
fun BookmarkedAdhyayCard(adhyayIndex: Int, onClick: () -> Unit) {
    val title = Texts.chapterTitle(adhyayIndex)
    val description = Texts.chapter(LocalContext.current, adhyayIndex)?.description.orEmpty()
    
    Card(
        modifier = Modifier
            .width(190.dp)
            .heightIn(min = 220.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF8B5A2B)), // Brownish wood color
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                color = Color(0xFFFFEAC0),
                style = MaterialTheme.typography.bodySmall,
                minLines = 2,
                maxLines = 2,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Image(
                painter = painterResource(id = R.drawable.swami_custom),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
    }
}

/** Always shows the whole picture: its card keeps the picture's shape and stays shorter than the screen. */
@Composable
fun ModernHeader(currentDate: String) {
    val picture = painterResource(id = R.drawable.swami_custom)
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.55f).dp
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier
                .heightIn(max = maxHeight)
                .aspectRatio(picture.intrinsicSize.width / picture.intrinsicSize.height)
                .clip(RoundedCornerShape(24.dp)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Image(
                painter = picture,
                contentDescription = "श्री स्वामी समर्थ",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun DashboardCard(title: String, iconResId: Int, subtitle: String? = null, onClick: () -> Unit) {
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
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = iconResId),
                        contentDescription = title,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (subtitle != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
            )
        }
    }
}

