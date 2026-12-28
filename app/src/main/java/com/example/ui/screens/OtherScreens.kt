package com.example.ui.screens
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.utils.SettingsManager
import com.example.ui.components.FontSettingsBottomSheet
import com.example.ui.components.ListenBar
import com.example.ui.components.spokenPassage
import com.example.utils.ReadAloud
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utils.paragraphs
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.navigation.NavController
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.text.style.TextAlign

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BhaktiScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("भक्ती") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Button(onClick = { /* Navigate to Aarti */ }, modifier = Modifier.fillMaxWidth().height(64.dp)) { Text("स्वामी आरती संग्रह", style = MaterialTheme.typography.titleMedium) }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { /* Navigate to Pothi */ }, modifier = Modifier.fillMaxWidth().height(64.dp)) { Text("स्तोत्र आणि मंत्र संग्रह", style = MaterialTheme.typography.titleMedium) }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { /* Navigate to Mantra */ }, modifier = Modifier.fillMaxWidth().height(64.dp)) { Text("पारायण पद्धती", style = MaterialTheme.typography.titleMedium) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MandirScreen(navController: NavController) {
    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("डिजिटल मंदिर") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            ) 
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("येथे डिजिटल मंदिर येईल (उदा. दिवा लावणे, फुले अर्पण करणे)")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("प्रोफाइल") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            ) 
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("वापरकर्ता प्रोफाइल आणि सेटिंग्ज")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StotraMantraSangrahScreen(navController: NavController) {
    val stotras = com.example.data.Texts.stotras(LocalContext.current)

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("स्तोत्र आणि मंत्र") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            ) 
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(stotras) { stotra ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController.navigate("stotra_reading/${stotra.id}") },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (stotra.id + 1).toMarathiNumber(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = stotra.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParayanPaddhatiScreen(navController: NavController) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager.getInstance(context) }
    val fontSize by settingsManager.fontSize.collectAsState()
    val isBold by settingsManager.isBold.collectAsState()

    var showFontSettings by remember { mutableStateOf(false) }

    val qnaList = listOf(
        Pair("१. पारायण म्हणजे काय आणि ते कोणत्या हेतूने करावे?", "श्री स्वामी समर्थ सारामृत श्रद्धेने, भक्तिभावाने आणि नियमांचे पालन करून वाचणे म्हणजे पारायण होय. पारायण हे केवळ वाचन नसून एक आध्यात्मिक साधना आहे.\n\nआरोग्य, मनःशांती, शिक्षण, नोकरी, व्यवसाय, कौटुंबिक सुख, संततीप्राप्ती किंवा अडलेली कामे पूर्ण होण्यासाठी पारायण करता येते."),
        Pair("२. पारायण सुरू करण्यापूर्वी कोणती तयारी करावी?", "• अंघोळ करून स्वच्छ आणि पवित्र अवस्थेत बसावे.\n• रोजची देवपूजा करावी.\n• श्री स्वामी समर्थांच्या फोटोची किंवा मूर्तीची पूजा करावी.\n• मनातील इच्छा किंवा संकल्प स्वामींना सांगावा.\n• स्वच्छ कपडे परिधान करावेत.\n• घरात शांत वातावरण ठेवावे."),
        Pair("३. पारायण कसे आणि किती दिवस करावे?", "• दररोज एक अध्याय वाचू शकता.\n• सात अध्यायांप्रमाणे तीन दिवसांत संपूर्ण पारायण करू शकता.\n• वेळ असल्यास एका दिवसात सर्व २१ अध्याय वाचू शकता.\n\nसकाळची वेळ सर्वोत्तम मानली जाते. शक्य असल्यास सकाळी ८ वाजता वाचन सुरू करावे. वाचन घाईघाईत करू नये. प्रत्येक शब्दाचा अर्थ समजून घेण्याचा प्रयत्न करावा आणि श्री स्वामी समर्थ आपल्या समोर बसले आहेत, अशी भावना ठेवावी."),
        Pair("४. पारायण करताना कोणते नियम पाळावेत आणि कोणत्या गोष्टी टाळाव्यात?", "• ब्रह्मचर्य आणि सदाचरण पाळावे.\n• परनिंदा, भांडणे आणि वादविवाद टाळावेत.\n• अशौच असताना पारायण करू नये.\n• महिलांनीही हे पारायण करू शकतात.\n• ज्यांना खाली बसता येत नाही त्यांनी खुर्चीवर बसावे.\n• आजारी व्यक्तीसाठीही पारायण करता येते.\n• विद्यार्थ्यांनी महिन्यातून एकदा तीन दिवसांत पारायण केल्यास अभ्यासात प्रगती होण्यास मदत होते."),
        Pair("५. पारायण पूर्ण झाल्यानंतर काय करावे आणि त्याचे फळ काय आहे?", "पारायण पूर्ण झाल्यानंतर स्वामींना नैवेद्य दाखवावा, आरती करावी आणि प्रसाद वाटावा. त्यानंतर \"श्री स्वामी समर्थ\" या नामाचा १०८ वेळा जप करावा. शक्य असल्यास दानधर्म करावा.\n\nपारायणामुळे संकटातून सुटका, मानसिक शांती, दुःख आणि कष्टांचा नाश, आरोग्य, समृद्धी आणि मनोकामना पूर्ण होण्यास मदत होते, अशी श्रद्धा आहे.\n\nविशेष संकल्प पूर्ण करण्यासाठी १२ पारायणे करण्याची प्रथा आहे. बारा पारायणे पूर्ण झाल्यानंतर स्वामींच्या मठाला भेट देऊन पोथीचे दान करावे.\n\nभिऊ नकोस, मी तुझ्या पाठीशी आहे.")
    )
    val readAloud = viewModel<ReadAloud>()
    val spoken = readAloud.state.collectAsState().value.current
    // Each question is followed by the paragraphs of its answer.
    val passages = qnaList.flatMap { (question, answer) -> listOf(question) + paragraphs(answer) }

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("पारायण पद्धती") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showFontSettings = true }) {
                        Icon(imageVector = Icons.Default.FormatSize, contentDescription = "Font Settings")
                    }
                }
            ) 
        },
        bottomBar = { ListenBar(readAloud, passages) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "पारायण मार्गदर्शिका",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            var next = 0
            qnaList.forEach { (question, answer) ->
                val first = next
                next += 1 + paragraphs(answer).size
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = question,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = (fontSize + 2).sp,
                                lineHeight = ((fontSize + 2) * 1.5f).sp,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth().spokenPassage(spoken == first)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Paragraphs(
                            text = answer,
                            spokenIndex = spoken?.let { it - first - 1 },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = fontSize.sp,
                                lineHeight = (fontSize * 1.6f).sp,
                                fontWeight = if (isBold) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FalshrutiScreen(navController: NavController) {
    val falshrutiPoints = listOf(
        "१. घरातील शुभकार्ये निर्विघ्नपणे पार पडतील.",
        "२. प्रवास सुखकर व सुरक्षित होईल.",
        "३. रखडलेली शासकीय कामे लवकर पूर्ण होतील.",
        "४. घरात अन्न-धान्याची सदैव बरकत राहील.",
        "५. गुरुंवर श्रद्धा ठेवा; हट्ट टाळा.",
        "६. धन-संपत्तीचे रक्षण होऊन चोरी टळेल.",
        "७. सद्गुरूंचे मार्गदर्शन लाभेल.",
        "८. नकारात्मकता व अडथळे दूर होतील.",
        "९. मनात दया व दानशूरपणा वाढेल.",
        "१०. संततीसुखाचा योग लाभेल.",
        "११. गुरुसेवा व गुरुकृपा लाभेल.",
        "१२. गुरुसेवेत येणारे विघ्न दूर होतील.",
        "१३. अडकलेले धन परत मिळून आर्थिक स्थैर्य येईल.",
        "१४. “श्री स्वामी समर्थ” नामजप फलदायी ठरेल.",
        "१५. दारिद्र्य दूर होऊन समृद्धी लाभेल.",
        "१६. श्रद्धा व प्रयत्नांनी व्यवसायात प्रगती होईल.",
        "१७. गुरुभक्ती वाढून गुरुकृपा लाभेल.",
        "१८. सद्विचारांनी जीवन सन्मार्गी लागेल.",
        "१९. योग व साधनेत प्रगती होईल.",
        "२०. भेदभाव दूर होऊन अध्यात्मिक ज्ञान लाभेल.",
        "२१. संकटे दूर होऊन स्वामींचा आधार लाभेल."
    )
    val readAloud = viewModel<ReadAloud>()
    val spoken = readAloud.state.collectAsState().value.current
    val passages = falshrutiPoints + "॥ श्री स्वामी समर्थ ॥"

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("फलश्रुती") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            ) 
        },
        bottomBar = { ListenBar(readAloud, passages) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "फलश्रुती",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "अध्याय वाचनाचे फायदे",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                falshrutiPoints.forEachIndexed { i, point ->
                    Text(
                        text = point,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.fillMaxWidth().spokenPassage(spoken == i)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "॥ श्री स्वामी समर्थ ॥",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().spokenPassage(spoken == falshrutiPoints.size),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtsavScreen(navController: NavController) {
    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("उत्सव आणि सण") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            ) 
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { 
            Text("उत्सव आणि सण") 
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutUsScreen(navController: NavController) {
    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("आमच्याबद्दल") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            ) 
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "श्री स्वामी समर्थ - भक्ती आणि आध्यात्मिक सेवा हे ॲप श्री स्वामी समर्थ महाराजांच्या भक्तांसाठी तयार करण्यात आले आहे.\n\nया ॲपचा उद्देश भक्तांना आरती, मंत्र, पोथी, नामजप, पारायण आणि इतर आध्यात्मिक माहिती एकाच ठिकाणी सहज उपलब्ध करून देणे हा आहे.\n\nहे ॲप विशेषतः ज्येष्ठ नागरिकांना लक्षात घेऊन विकसित करण्यात आले आहे. त्यामुळे साधी मराठी भाषा, मोठी अक्षरे आणि वापरण्यास सोपा इंटरफेस यांना प्राधान्य देण्यात आले आहे.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Justify,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "उपलब्ध सुविधा",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            val features = listOf(
                "श्री स्वामी समर्थांचे दर्शन",
                "आरती संग्रह",
                "मंत्र संग्रह",
                "सारामृत पोथी",
                "डिजिटल जपमाळ",
                "पारायण मार्गदर्शिका",
                "ध्यान",
                "सुविचार"
            )
            
            Column(modifier = Modifier.align(Alignment.Start).padding(start = 8.dp)) {
                features.forEach { feature ->
                    Text(
                        text = "• $feature",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "ॲपची माहिती",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "आवृत्ती (Version): 1.0.0\nभाषा: मराठी\nशेवटचे अद्यतन: आवश्यकतेनुसार",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "भक्तांना आध्यात्मिक मार्गदर्शन आणि भक्तीचा अनुभव देणे, हा यामागील मुख्य उद्देश आहे.\n\nया ॲपमधील माहिती विविध धार्मिक आणि सार्वजनिक स्रोतांच्या आधारे संकलित करण्यात आली आहे. काही त्रुटी आढळल्यास कृपया आम्हाला कळवा.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Justify,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "संपर्क करा",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "आपल्याला काही सूचना, प्रश्न किंवा तक्रारी असल्यास, कृपया आमच्याशी संपर्क साधा.\n\nई-मेल: spsntechnologies@gmail.com\n\nआपल्या सूचना आणि अभिप्रायांचे आम्ही नेहमीच स्वागत करतो.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.spsn_logo),
                contentDescription = "SPSN Technologies Logo",
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))

            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "\"भिऊ नकोस, मी तुझ्या पाठीशी आहे.\"",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "॥ श्री स्वामी समर्थ ॥",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/** Shows each paragraph of [text] on its own, so that the one being read aloud can be marked. */
@Composable
private fun Paragraphs(
    text: String,
    spokenIndex: Int?,
    style: androidx.compose.ui.text.TextStyle,
    color: androidx.compose.ui.graphics.Color,
    textAlign: TextAlign? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        paragraphs(text).forEachIndexed { i, paragraph ->
            Text(
                text = paragraph,
                style = style,
                color = color,
                textAlign = textAlign,
                modifier = Modifier.fillMaxWidth().spokenPassage(spokenIndex == i)
            )
        }
    }
}

@Composable
fun ExpandableQuestionCard(
    question: String,
    answer: String,
    fontSize: Float,
    isBold: Boolean,
    /** The paragraph being read aloud: 0 for the question, then the answer. */
    spokenIndex: Int? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val isSpoken = spokenIndex != null
    LaunchedEffect(isSpoken) { if (isSpoken) expanded = true }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = question,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = (fontSize + 2).sp,
                        lineHeight = ((fontSize + 2) * 1.5f).sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f).spokenPassage(spokenIndex == 0)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Paragraphs(
                    text = answer,
                    spokenIndex = spokenIndex?.let { it - 1 },
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = fontSize.sp,
                        lineHeight = (fontSize * 1.6f).sp,
                        fontWeight = if (isBold) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                    ),
                    textAlign = TextAlign.Justify,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwaminVishayiMahitiScreen(navController: NavController) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager.getInstance(context) }
    val fontSize by settingsManager.fontSize.collectAsState()
    val isBold by settingsManager.isBold.collectAsState()

    var showFontSettings by remember { mutableStateOf(false) }

    val questions = listOf(
        Pair(
            "स्वामी समर्थ कसे प्रकट झाले?",
            """अक्कलकोटचे श्रीस्वामी समर्थ श्री दत्तात्रयांचे तिसरे अवतार असल्याचे मानले जातात. आपल्या अवतार समाप्तीच्या वेळी श्री नृसिंहसरस्वती श्री शैल्य येथून कर्दळी वनात जाऊन तेथे तपश्चर्येला बसले होते तेव्हा काही काळातरांने त्यांच्याभोवती वारूळ तयार झाले. नंतर साडेतीनशे वर्षे गेली आणि एके दिवशी एक लाकूडतोड्याचा लाकूड तोडताना घाव चुकला आणि वारुळावर पडला. तेव्हा त्या वारुळातून श्री स्वामी समर्थ प्रकट झाल्याचे सांगितले जाते.

लाकूडतोड्याच्या कुऱ्हाडीचा घाव जेव्हा वारुळावर बसला तर तो श्रीस्वामी समर्थांच्या मांडीवर लागला ज्याने स्वामी समर्थ समाधीतून जागे झाले. कुऱ्हाडीचा वार त्यांच्या मांडीवर स्पष्ट दिसत असे. श्री स्वामी समर्थ तेथून श्री काशीक्षेत्री प्रकट झाले. नंतर तेथून गंगा काठाने कलकत्ता, जगन्नाथपुरी मार्गाने गोदावरी तीरावर आले. प्रथम श्रीस्वामी समर्थ मंगळवेढे गावात प्रकट झाले.

ते रानात वास्तव्य करायचे आणि क्वचितच गावात जात असे. गावात आल्यावर एक ब्राह्मण कुटुंब श्री स्वामी महाराजांना भोजन देत असे. नंतर स्वामी समर्थ पंढरपूर, मोहोळ, सोलापूर ह्या ठिकाणी वास्तव्य करून अक्कलकोट येथे आले. इसवी सन १८५६ मध्ये स्वामी महाराजांनी अक्कलकोटमध्ये प्रवेश केला तेव्हा त्यांनी तीन दिवस अन्न देखील ग्रहण केले नव्हते. भक्त चोळाप्पा स्वामींना आपल्या घरी घेऊन गेले आणि त्यांना भोजन दिले. तेव्हापासून चोळाप्पा स्वामींचे एकनिष्ठ शिष्य झाले.

श्री स्वामींच्या प्रचिती अक्कलकोट येथील लोकांना येऊ लागली. मग लोक त्यांच्या दर्शनास येऊ लागले. अक्कलकोट येथे स्वामी महाराज प्रथम खंडोबाच्या देवळातील कट्ट्यावर स्थानापन्न झाले. पुढे वटवृक्षाखाली येऊन त्यांनी तप:साधना केली. स्वामींच्या अक्कलकोट येथील २२ वर्षांच्या वास्तव्यात हे स्थळ तीर्थक्षेत्र झाले. येथे त्यांनी जगातील अनेकांना मार्गदर्शन केले."""
        ),
        Pair(
            "श्री स्वामी समर्थांचा जन्म कधी झाला ?",
            """इसवी सन १८५६ ते १८७८ १९व्या शतकात. महाराष्ट्रातील अक्कलकोट येथे दत्त संप्रदायातील थोर संत होऊन गेले. स्वामींना महाराष्ट्र, कर्नाटक आणि आंध्र प्रदेशात गाणगापूरचे स्वामी 'नृसिंह सरस्वती' म्हणून ओळखले जाते, तर काही ठिकाणी त्यांना 'चंचल भारती' आणि 'दिगंबर स्वामी' म्हणूनही ओळखले जाते. श्रीपाद वल्लभ व नृसिंहसरस्वती यांच्या नंतर श्री दत्तात्रय हे तीसरे पूर्णावतार आहे. अशी आख्यायिका आहे. गाणगापुरातील श्री नृसिंह सरस्वती हेच श्री शैलमजवळील कर्दळीवनातून स्वामी समर्थांच्या रूपात प्रकट झाले. स्वामी समर्थांच्या मुखातून निघाले उद्गार नृसिंह सरस्वती अवतार असल्याचे समजते. तेथून ते आसे तुहिमाचलास गेले.

इ.स. १८५६ च्या सुमारास स्वामी समर्थ मंगळवेढ्यातुन अक्कलकोट आले त्यांनी गावातील खंडोबा मंदिरात मुक्काम केला तो दिवस चैत्र शुद्ध द्वितीया, शके १७७८, अनल नाम संवत्सरे, दि. ०६/०४/१८५६ होता

श्री नृसिंह सरस्वती ह्यांनी गाणगापुरात पादुकांची स्थापना केल्यानंतर आंध्रप्रदेशातील श्री शैल्यम क्षेत्राजवळ कर्दळीवनात अदृश्य झाले. ३०० वर्ष कठोर तपश्चर्या करत असताना मुंग्यांनी त्यांचा वर वारूळ केले. एके दिवशी एक लाकूडतोड्या त्या वनात लाकूड तोडीत असतांना त्याचा हातून कुऱ्हाड निसटून त्या वारुळांवर पडली. कुऱ्हाड वारुळावर पडताच त्यातून रक्ताची धार उडाली. त्याच क्षणात दिव्य तेज पुंजातून त्या लाकूडतोड्यासमोर एक आजानुबाहू तेजस्वी मूर्ती प्रकटली ते अक्कलकोटचे स्वामी समर्थ असे.

आपल्याहातून एक महापुरुष जखमी झाल्याचे समजल्यावर त्याला दुःख व भय वाटू लागले. त्यांनी त्या लाकूडतोड्यास अभय व आशीर्वाद देऊन गंगातीरी प्रयाण केले. इ.स. १८५६ साली स्वामीने अक्कलकोट मध्ये अवतरले त्यामुळे अक्कलकोट हे तीर्थक्षेत्र झाले.

स्वामींनी श्रीक्षेत्र त्रयम्बकेश्वर येथे शेगावच्या श्री गजानन महाराज आणि शिर्डीचे श्री साई महाराजांना दीक्षा दिली. तत्पश्चात स्वामी पंढरपूर, मोहोळ भ्रमण करीत सोलापुरास आले. त्यानंतर सोलापुरात आले. मंगळवेढे गावात राहून त्यांनी आपल्या लीलेने भक्तांना दुःख मुक्त केले.चोळप्पा यांनी स्वामींची अनन्यभावे भक्ती आणि सेवा केली.
"भिऊ नकोस मी तुझ्या पाठीशी आहे" असे म्हणून स्वामी सतत आपल्या पाठीशी असून आपल्याला मार्ग दाखवीत आहे."""
        )
    )
    val readAloud = viewModel<ReadAloud>()
    val spoken = readAloud.state.collectAsState().value.current
    // Each question is followed by the paragraphs of its answer.
    val passages = questions.flatMap { (question, answer) -> listOf(question) + paragraphs(answer) }

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("स्वामींविषयी माहिती") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showFontSettings = true }) {
                        Icon(imageVector = Icons.Default.FormatSize, contentDescription = "Font Settings")
                    }
                }
            ) 
        },
        bottomBar = { ListenBar(readAloud, passages) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            var next = 0
            questions.forEach { (question, answer) ->
                val passagesHere = next..next + paragraphs(answer).size
                next = passagesHere.last + 1
                ExpandableQuestionCard(
                    question = question,
                    answer = answer,
                    fontSize = fontSize,
                    isBold = isBold,
                    spokenIndex = spoken?.takeIf { it in passagesHere }?.let { it - passagesHere.first }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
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