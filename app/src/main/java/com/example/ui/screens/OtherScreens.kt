package com.example.ui.screens
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.net.toUri
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.ui.Screen
import com.example.utils.SettingsManager
import com.example.ui.components.FontSettingsBottomSheet
import com.example.ui.components.ListenBar
import com.example.ui.components.spokenPassage
import com.example.utils.ReadAloud
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.utils.paragraphs
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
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
fun StotraMantraSangrahScreen(navController: NavController) {
    val stotras = com.example.data.Texts.stotras(LocalContext.current)

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("स्तोत्र आणि मंत्र") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "मागे जा")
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
        Pair("४. पारायण करताना कोणते नियम पाळावेत आणि कोणत्या गोष्टी टाळाव्यात?", "• ब्रह्मचर्य आणि सदाचरण पाळावे.\n• परनिंदा, भांडणे आणि वादविवाद टाळावेत.\n• अशौच असताना पारायण करू नये.\n• महिलाही हे पारायण करू शकतात.\n• ज्यांना खाली बसता येत नाही त्यांनी खुर्चीवर बसावे.\n• आजारी व्यक्तीसाठीही पारायण करता येते.\n• विद्यार्थ्यांनी महिन्यातून एकदा तीन दिवसांत पारायण केल्यास अभ्यासात प्रगती होण्यास मदत होते."),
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
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { navController.navigate(Screen.ParayanPlan.route) { launchSingleTop = true } },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            ) { Text("१, ३ किंवा ७ दिवसांचे पारायण", textAlign = TextAlign.Center) }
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
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager.getInstance(context) }
    val fontSize by settingsManager.fontSize.collectAsState()
    val isBold by settingsManager.isBold.collectAsState()

    var showFontSettings by remember { mutableStateOf(false) }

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
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = fontSize.sp,
                            lineHeight = (fontSize * 1.6f).sp,
                            fontWeight = if (isBold) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                        ),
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
private const val CONTACT_EMAIL = "spsntechnologies@gmail.com"

/** Opens the email app of the phone with a message to us. The version in the subject helps to answer it. */
private fun sendEmail(context: Context) {
    val subject = Uri.encode("श्री स्वामी समर्थ ॲप ${BuildConfig.VERSION_NAME}: सूचना")
    try {
        context.startActivity(Intent(Intent.ACTION_SENDTO, "mailto:$CONTACT_EMAIL?subject=$subject".toUri()))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "ई-मेल ॲप सापडले नाही. पत्ता: $CONTACT_EMAIL", Toast.LENGTH_LONG).show()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutUsScreen(navController: NavController) {
    val context = LocalContext.current
    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("आमच्याबद्दल") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "मागे जा")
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
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.swami_icon),
                contentDescription = "श्री स्वामी समर्थ ॲपचा लोगो",
                modifier = Modifier.size(160.dp)
            )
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
                text = "आवृत्ती (Version): ${BuildConfig.VERSION_NAME}\nभाषा: मराठी",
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
            
            // Google Play asks for the privacy policy inside the app as well as on the store page.
            Text(
                text = "गोपनीयता धोरण (Privacy Policy)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "• हे ॲप आपली कोणतीही वैयक्तिक माहिती गोळा करत नाही आणि कोणालाही पाठवत नाही.\n" +
                    "• बुकमार्क, जपाची रोजची नोंद, पारायणाची प्रगती, वाचनाची जागा आणि सेटिंग्ज आपल्या फोनमध्येच राहतात. फोनचा बॅकअप चालू असल्यास त्यांची प्रत आपल्या Google खात्यात ठेवली जाऊ शकते.\n" +
                    "• ॲप काढून टाकल्यावर फोनमधील ही माहिती पुसली जाते.\n" +
                    "• “ऐका” दाबल्यावर पानावरील मजकूर फोनमधील आवाजाचे ॲप वाचते.\n" +
                    "• YouTube ची लिंक उघडल्यास YouTube चे स्वतःचे गोपनीयता धोरण लागू होते.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.align(Alignment.Start)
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
                text = "आपल्याला काही सूचना, प्रश्न किंवा तक्रारी असल्यास, कृपया आमच्याशी संपर्क साधा.\n\nई-मेल: $CONTACT_EMAIL\n\nआपल्या सूचना आणि अभिप्रायांचे आम्ही नेहमीच स्वागत करतो.",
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
                    .clickable(onClickLabel = "ई-मेल पाठवा") { sendEmail(context) }
            )
            TextButton(onClick = { sendEmail(context) }, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.Default.Email, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("आम्हाला ई-मेल पाठवा", style = MaterialTheme.typography.titleMedium)
            }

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
                    contentDescription = if (expanded) "बंद करा" else "उघडा",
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
