package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyThought
import com.example.ui.theme.PothiEdge
import com.example.ui.theme.PothiFont
import com.example.ui.theme.PothiInk
import com.example.ui.theme.PothiPaper
import com.example.ui.theme.PothiRed

/** Today's verse on a loose page of a handwritten pothi, with its red margins and the hole for the string. */
@Composable
fun ThoughtLeaf(thought: DailyThought, onOpen: () -> Unit, onShare: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Brush.horizontalGradient(listOf(PothiEdge, PothiPaper, PothiPaper, PothiEdge)))
            .drawBehind {
                listOf(14.dp, 18.dp).forEach {
                    val x = it.toPx()
                    drawLine(PothiRed, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                    drawLine(PothiRed, Offset(size.width - x, 0f), Offset(size.width - x, size.height), 1.dp.toPx())
                }
            }
            .padding(horizontal = 24.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("॥ आजचा विचार ॥", color = PothiRed, fontFamily = PothiFont, fontSize = 18.sp, lineHeight = 26.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            thought.lines.joinToString("\n"),
            color = PothiInk,
            fontFamily = PothiFont,
            fontSize = 21.sp,
            lineHeight = 32.sp,
            textAlign = TextAlign.Center
        )
        Text(thought.source, color = PothiInk.copy(alpha = 0.8f), fontSize = 14.sp, lineHeight = 22.sp, textAlign = TextAlign.Center)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val colors = ButtonDefaults.textButtonColors(contentColor = PothiRed)
            TextButton(onClick = onOpen, colors = colors) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(20.dp))
                Text("  पोथीत वाचा", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = onShare, colors = colors) {
                Icon(Icons.Default.Share, null, Modifier.size(20.dp))
                Text("  पाठवा", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
