package com.flowkey.app.ime

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class StripItem(
    val id: String,
    val label: String,
    val isNudge: Boolean = false,
    val onClick: () -> Unit = {},
    val onDismiss: (() -> Unit)? = null,
)

@Composable
fun AgentStrip(
    items: List<StripItem>,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = items.isNotEmpty(),
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier,
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1A1A2E))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(items, key = { it.id }) { item ->
                StripChip(item)
            }
        }
    }
}

@Composable
private fun StripChip(item: StripItem) {
    val bgColor = if (item.isNudge) Color(0xFF6B3FA0) else Color(0xFF2D2D44)
    Row(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(16.dp))
            .clickable { item.onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = item.label,
            color = Color.White,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 220.dp),
        )
        item.onDismiss?.let {
            Text(
                text = "×",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 14.sp,
                modifier = Modifier.clickable { it() },
            )
        }
    }
}
