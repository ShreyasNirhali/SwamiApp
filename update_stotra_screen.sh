#!/bin/bash
cat << 'INNER_EOF' > /tmp/replacement.kt
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            androidx.compose.foundation.lazy.LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(com.example.data.StotraData.stotraList.size) { index ->
                    val stotra = com.example.data.StotraData.stotraList[index]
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
                                    .androidx.compose.ui.draw.clip(androidx.compose.foundation.shape.CircleShape)
                                    .androidx.compose.foundation.background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (index + 1).toMarathiNumber(),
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
INNER_EOF

# Replace lines 98 to 121 in app/src/main/java/com/example/ui/screens/OtherScreens.kt
sed -i '98,121c\
        Column(\
            modifier = Modifier\
                .padding(padding)\
                .fillMaxSize()\
        ) {\
            androidx.compose.foundation.lazy.LazyColumn(\
                contentPadding = PaddingValues(16.dp),\
                verticalArrangement = Arrangement.spacedBy(16.dp)\
            ) {\
                items(com.example.data.StotraData.stotraList.size) { index ->\
                    val stotra = com.example.data.StotraData.stotraList[index]\
                    Card(\
                        modifier = Modifier\
                            .fillMaxWidth()\
                            .clickable { navController.navigate("stotra_reading/${stotra.id}") },\
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),\
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)\
                    ) {\
                        Row(\
                            modifier = Modifier\
                                .fillMaxWidth()\
                                .padding(16.dp),\
                            verticalAlignment = Alignment.CenterVertically\
                        ) {\
                            Box(\
                                modifier = Modifier\
                                    .size(40.dp)\
                                    .androidx.compose.ui.draw.clip(androidx.compose.foundation.shape.CircleShape)\
                                    .androidx.compose.foundation.background(MaterialTheme.colorScheme.primaryContainer),\
                                contentAlignment = Alignment.Center\
                            ) {\
                                Text(\
                                    text = (index + 1).com.example.ui.screens.toMarathiNumber(),\
                                    style = MaterialTheme.typography.titleMedium,\
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,\
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold\
                                )\
                            }\
                            Spacer(modifier = Modifier.width(16.dp))\
                            Text(\
                                text = stotra.title,\
                                style = MaterialTheme.typography.titleMedium,\
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,\
                                color = MaterialTheme.colorScheme.onSurface\
                            )\
                        }\
                    }\
                }\
            }\
        }' app/src/main/java/com/example/ui/screens/OtherScreens.kt
