package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontSettingsBottomSheet(
    showSheet: Boolean,
    onDismiss: () -> Unit,
    fontSize: Float,
    onFontSizeChange: (Float) -> Unit,
    isBold: Boolean,
    onIsBoldChange: (Boolean) -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState()
) {
    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "अक्षर मांडणी (Font Settings)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = {
                        onFontSizeChange(18f)
                        onIsBoldChange(false)
                    }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset")
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "अक्षरांचा आकार (Font Size)",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("A", fontSize = 14.sp, modifier = Modifier.padding(end = 8.dp))
                        Slider(
                            value = fontSize,
                            onValueChange = onFontSizeChange,
                            valueRange = 14f..36f,
                            modifier = Modifier.weight(1f)
                        )
                        Text("A", fontSize = 24.sp, modifier = Modifier.padding(start = 8.dp))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "अक्षराची जाडी (Font Weight)",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ElevatedFilterChip(
                            selected = !isBold,
                            onClick = { onIsBoldChange(false) },
                            label = { Text("साधारण (Normal)", modifier = Modifier.padding(8.dp)) }
                        )
                        ElevatedFilterChip(
                            selected = isBold,
                            onClick = { onIsBoldChange(true) },
                            label = { Text("ठळक (Bold)", modifier = Modifier.padding(8.dp)) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
