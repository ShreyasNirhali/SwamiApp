package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Mantra
import com.example.ui.theme.headerBrush
import com.example.utils.JapaManager

/** The list to choose a mantra from. The last row, [JapaManager.CUSTOM_MANTRA], is the reader's own. */
@Composable
fun MantraPicker(
    mantras: List<Mantra>,
    customMantra: String,
    selectedId: String,
    darkMode: Boolean,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val rows = mantras + Mantra(JapaManager.CUSTOM_MANTRA, "स्वतःचा मंत्र लिहा...", customMantra)
    val listState = rememberLazyListState(
        // Two rows above the chosen one, so that it is clear that the list goes on in both directions.
        (rows.indexOfFirst { it.id == selectedId } - 2).coerceAtLeast(0)
    )
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 24.dp)
                .widthIn(max = 560.dp)
                .border(1.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(24.dp))
        ) {
            Column {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBrush(darkMode))
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text("मंत्र निवडा", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        "जपासाठी आपला आवडता मंत्र निवडा",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .scrollBar(listState, MaterialTheme.colorScheme.primary)
                        .selectableGroup()
                ) {
                    itemsIndexed(rows, key = { _, mantra -> mantra.id }) { index, mantra ->
                        MantraRow(mantra, selected = mantra.id == selectedId) { onSelect(mantra.id) }
                        if (index < rows.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.align(Alignment.End).padding(12.dp)
                ) { Text("रद्द करा") }
            }
        }
    }
}

@Composable
private fun MantraRow(mantra: Mantra, selected: Boolean, onClick: () -> Unit) {
    val isCustom = mantra.id == JapaManager.CUSTOM_MANTRA
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(start = 20.dp, end = 24.dp, top = 12.dp, bottom = 12.dp)
    ) {
        if (isCustom) {
            Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = if (isCustom) mantra.title else "॥ ${mantra.title} ॥",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (mantra.text.isNotEmpty()) {
                Text(
                    text = mantra.text.lines().filter { it.isNotBlank() }.joinToString(" "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(unselectedColor = MaterialTheme.colorScheme.primary)
        )
    }
}

/** Shows how far a long list is scrolled. The rows are almost equally high, so counting them is enough. */
private fun Modifier.scrollBar(state: LazyListState, color: Color) = drawWithContent {
    drawContent()
    val info = state.layoutInfo
    val first = info.visibleItemsInfo.firstOrNull() ?: return@drawWithContent
    if (!state.canScrollForward && !state.canScrollBackward) return@drawWithContent
    val rowHeight = info.visibleItemsInfo.sumOf { it.size }.toFloat() / info.visibleItemsInfo.size
    val content = rowHeight * info.totalItemsCount
    val scrolled = rowHeight * first.index - first.offset
    val width = 5.dp.toPx()
    val height = size.height * (size.height / content).coerceAtMost(1f)
    val top = (size.height * scrolled / content).coerceIn(0f, size.height - height)
    val left = size.width - width - 2.dp.toPx()
    drawRoundRect(color.copy(alpha = 0.2f), Offset(left, 0f), Size(width, size.height), CornerRadius(width))
    drawRoundRect(color, Offset(left, top), Size(width, height), CornerRadius(width))
}

@Composable
fun CustomMantraDialog(initial: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("स्वतःचा मंत्र लिहा") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(1000) },
                label = { Text("आपला मंत्र") },
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(text.trim()) }, enabled = text.isNotBlank()) { Text("जतन करा") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("रद्द करा") } }
    )
}

/** A text to read, such as the whole mantra. */
@Composable
fun ReadingDialog(title: String, text: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("बंद करा") } }
    )
}
