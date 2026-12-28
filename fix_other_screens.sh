#!/bin/bash
cat << 'INNER_EOF' > /tmp/imports.kt
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
INNER_EOF

# add imports to top of OtherScreens.kt if they don't exist
sed -i '3r /tmp/imports.kt' app/src/main/java/com/example/ui/screens/OtherScreens.kt

# rewrite the StotraMantraSangrahScreen cleanly
cat << 'INNER_EOF' > /tmp/stotra_screen.kt
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StotraMantraSangrahScreen(navController: NavController) {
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
                items(com.example.data.StotraData.stotraList) { stotra ->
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
INNER_EOF

# We will just replace from 'fun StotraMantraSangrahScreen' to the end of that function.
# It might be easier to just rebuild the file. Let me check its content.
