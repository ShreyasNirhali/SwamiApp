import re

with open('app/src/main/java/com/example/ui/screens/OtherScreens.kt', 'r') as f:
    content = f.read()

replacement = """@Composable
fun ExpandableQuestionCard(
    question: String,
    answer: String,
    fontSize: Int,
    isBold: Boolean
) {
    var expanded by remember { mutableStateOf(false) }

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
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) androidx.compose.material.icons.Icons.Default.KeyboardArrowUp else androidx.compose.material.icons.Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = answer,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = fontSize.sp,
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
            
            ExpandableQuestionCard(
                question = "स्वामी समर्थ कसे प्रकट झाले?",
                answer = "अक्कलकोटचे श्रीस्वामी समर्थ श्री दत्तात्रयांचे तिसरे अवतार असल्याचे मानले जातात. आपल्या अवतार समाप्तीच्या वेळी श्री नृसिंहसरस्वती श्री शैल्य येथून कर्दळी वनात जाऊन तेथे तपश्चर्येला बसले होते तेव्हा काही काळातरांने त्यांच्याभोवती वारूळ तयार झाले. नंतर साडेतीनशे वर्षे गेली आणि एके दिवशी एक लाकूडतोड्याचा लाकूड तोडताना घाव चुकला आणि वारुळावर पडला. तेव्हा त्या वारुळातून श्री स्वामी समर्थ प्रकट झाल्याचे सांगितले जाते.\n\nलाकूडतोड्याच्या कुऱ्हाडीचा घाव जेव्हा वारुळावर बसला तर तो श्रीस्वामी समर्थांच्या मांडीवर लागला ज्याने स्वामी समर्थ समाधीतून जागे झाले. कुऱ्हाडीचा वार त्यांच्या मांडीवर स्पष्ट दिसत असे. श्री स्वामी समर्थ तेथून श्री काशीक्षेत्री प्रकट झाले. नंतर तेथून गंगा काठाने कलकत्ता, जगन्नाथपुरी मार्गाने गोदावरी तीरावर आले. प्रथम श्रीस्वामी समर्थ मंगळवेढे गावात प्रकट झाले.\n\nते रानात वास्तव्य करायचे आणि क्वचितच गावात जात असे. गावात आल्यावर एक ब्राह्मण कुटुंब श्री स्वामी महाराजांना भोजन देत असे. नंतर स्वामी समर्थ पंढरपूर, मोहोळ, सोलापूर ह्या ठिकाणी वास्तव्य करून अक्कलकोट येथे आले. इसवी सन १८५६ मध्ये स्वामी महाराजांनी अक्कलकोटमध्ये प्रवेश केला तेव्हा त्यांनी तीन दिवस अन्न देखील ग्रहण केले नव्हते. भक्त चोळाप्पा स्वामींना आपल्या घरी घेऊन गेले आणि त्यांना भोजन दिले. तेव्हापासून चोळाप्पा स्वामींचे एकनिष्ठ शिष्य झाले.\n\nश्री स्वामींच्या प्रचिती अक्कलकोट येथील लोकांना येऊ लागली. मग लोक त्यांच्या दर्शनास येऊ लागले. अक्कलकोट येथे स्वामी महाराज प्रथम खंडोबाच्या देवळातील कट्ट्यावर स्थानापन्न झाले. पुढे वटवृक्षाखाली येऊन त्यांनी तप:साधना केली. स्वामींच्या अक्कलकोट येथील २२ वर्षांच्या वास्तव्यात हे स्थळ तीर्थक्षेत्र झाले. येथे त्यांनी जगातील अनेकांना मार्गदर्शन केले.",
                fontSize = fontSize,
                isBold = isBold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            ExpandableQuestionCard(
                question = "श्री स्वामी समर्थांचा जन्म कधी झाला ?",
                answer = "इसवी सन १८५६ ते १८७८ १९व्या शतकात. महाराष्ट्रातील अक्कलकोट येथे दत्त संप्रदायातील थोर संत होऊन गेले. स्वामींना महाराष्ट्र, कर्नाटक आणि आंध्र प्रदेशात गाणगापूरचे स्वामी 'नृसिंह सरस्वती' म्हणून ओळखले जाते, तर काही ठिकाणी त्यांना 'चंचल भारती' आणि 'दिगंबर स्वामी' म्हणूनही ओळखले जाते. श्रीपाद वल्लभ व नृसिंहसरस्वती यांच्या नंतर श्री दत्तात्रय हे तीसरे पूर्णावतार आहे. अशी आख्यायिका आहे. गाणगापुरातील श्री नृसिंह सरस्वती हेच श्री शैलमजवळील कर्दळीवनातून स्वामी समर्थांच्या रूपात प्रकट झाले. स्वामी समर्थांच्या मुखातून निघाले उद्गार नृसिंह सरस्वती अवतार असल्याचे समजते. तेथून ते आसे तुहिमाचलास गेले.\n\nइ.स. १८५६ च्या सुमारास स्वामी समर्थ मंगळवेढ्यातुन अक्कलकोट आले त्यांनी गावातील खंडोबा मंदिरात मुक्काम केला तो दिवस चैत्र शुद्ध द्वितीया, शके १७७८, अनल नाम संवत्सरे, दि. ०६/०४/१८५६ होता\n\nश्री नृसिंह सरस्वती ह्यांनी गाणगापुरात पादुकांची स्थापना केल्यानंतर आंध्रप्रदेशातील श्री शैल्यम क्षेत्राजवळ कर्दळीवनात अदृश्य झाले. ३०० वर्ष कठोर तपश्चर्या करत असताना मुंग्यांनी त्यांचा वर वारूळ केले. एके दिवशी एक लाकूडतोड्या त्या वनात लाकूड तोडीत असतांना त्याचा हातून कुऱ्हाड निसटून त्या वारुळांवर पडली. कुऱ्हाड वारुळावर पडताच त्यातून रक्ताची धार उडाली. त्याच क्षणात दिव्य तेज पुंजातून त्या लाकूडतोड्यासमोर एक आजानुबाहू तेजस्वी मूर्ती प्रकटली ते अक्कलकोटचे स्वामी समर्थ असे.\n\nआपल्याहातून एक महापुरुष जखमी झाल्याचे समजल्यावर त्याला दुःख व भय वाटू लागले. त्यांनी त्या लाकूडतोड्यास अभय व आशीर्वाद देऊन गंगातीरी प्रयाण केले. इ.स. १८५६ साली स्वामीने अक्कलकोट मध्ये अवतरले त्यामुळे अक्कलकोट हे तीर्थक्षेत्र झाले.\n\nस्वामींनी श्रीक्षेत्र त्रयम्बकेश्वर येथे शेगावच्या श्री गजानन महाराज आणि शिर्डीचे श्री साई महाराजांना दीक्षा दिली. तत्पश्चात स्वामी पंढरपूर, मोहोळ भ्रमण करीत सोलापुरास आले. त्यानंतर सोलापुरात आले. मंगळवेढे गावात राहून त्यांनी आपल्या लीलेने भक्तांना दुःख मुक्त केले.चोळप्पा यांनी स्वामींची अनन्यभावे भक्ती आणि सेवा केली.\n\"भिऊ नकोस मी तुझ्या पाठीशी आहे\" असे म्हणून स्वामी सतत आपल्या पाठीशी असून आपल्याला मार्ग दाखवीत आहे.",
                fontSize = fontSize,
                isBold = isBold
            )
            
            Spacer(modifier = Modifier.height(32.dp))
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
}"""

pattern = r"@OptIn\(ExperimentalMaterial3Api::class\)\s*@Composable\s*fun SwaminVishayiMahitiScreen\(navController: NavController\) \{.*?\}(?=\n$|\n\n$)"
new_content = re.sub(r"@OptIn\(ExperimentalMaterial3Api::class\)\s*@Composable\s*fun SwaminVishayiMahitiScreen\(navController: NavController\) \{.*", replacement, content, flags=re.DOTALL)

with open('app/src/main/java/com/example/ui/screens/OtherScreens.kt', 'w') as f:
    f.write(new_content)

