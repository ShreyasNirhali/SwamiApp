package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LampGold
import com.example.ui.theme.PothiFont
import com.example.ui.theme.SanctumDark
import com.example.ui.theme.SanctumLight

/** A page that opens with a lamplit drawing, [hero], and goes on with [content] below it. */
@Composable
fun TemplePage(
    title: String,
    onBack: () -> Unit,
    sky: List<Color> = listOf(SanctumDark, SanctumLight),
    /** One button at the end of the title. */
    action: (@Composable () -> Unit)? = null,
    /** A bar below the page. It keeps clear of the navigation bar by itself. */
    bottomBar: (@Composable () -> Unit)? = null,
    hero: @Composable ColumnScope.() -> Unit,
    content: LazyListScope.() -> Unit
) = Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = if (bottomBar == null) WindowInsets.navigationBars.asPaddingValues() else PaddingValues(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                    .background(Brush.verticalGradient(sky))
                    .drawBehind { sanctumRays(center) }
                    .statusBarsPadding()
                    .padding(bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "मागे जा", tint = LampGold)
                    }
                    Text(
                        title,
                        fontFamily = PothiFont,
                        fontSize = 26.sp,
                        lineHeight = 36.sp,
                        color = LampGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).padding(end = if (action == null) 48.dp else 0.dp).semantics { heading() }
                    )
                    action?.invoke()
                }
                hero()
            }
        }
        content()
        item { Spacer(Modifier.height(12.dp)) }
    }
    bottomBar?.invoke()
}

/** A line of text under the drawing of a temple page. */
@Composable
fun HeroText(text: String, large: Boolean = false) = Text(
    text,
    color = if (large) Color.White else LampGold,
    fontFamily = if (large) PothiFont else null,
    fontSize = if (large) 28.sp else 18.sp,
    lineHeight = if (large) 38.sp else 26.sp,
    textAlign = TextAlign.Center,
    modifier = Modifier.padding(horizontal = 20.dp)
)
