package com.flowkey.app.ui.chat

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowkey.app.data.entities.AgentEvent
import com.flowkey.app.data.entities.EventType

@Composable
fun DigestCard(
    dateLabel: String,
    summary: String,
    events: List<AgentEvent>,
    onEventTap: (AgentEvent) -> Unit,
    onMarkDone: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(dateLabel == "Today") }

    Card(
        modifier = modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(dateLabel, fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 15.sp)
                Text(if (expanded) "▲" else "▼", color = Color.Gray, fontSize = 12.sp)
            }

            if (summary.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(summary, color = Color(0xFFAABBCC), fontSize = 13.sp, lineHeight = 18.sp)
            }

            if (expanded) {
                Spacer(Modifier.height(10.dp))
                events.filter { it.type !in listOf(EventType.CHAT_USER, EventType.CHAT_AGENT) }
                    .forEach { event ->
                        EventRow(event, onTap = { onEventTap(event) }, onDone = { onMarkDone(event.id) })
                        Spacer(Modifier.height(6.dp))
                    }
            }
        }
    }
}

@Composable
private fun EventRow(event: AgentEvent, onTap: () -> Unit, onDone: () -> Unit) {
    val typeColor = when (event.type) {
        EventType.TASK -> Color(0xFF6B9FFF)
        EventType.REMINDER -> Color(0xFFFFB347)
        EventType.NUDGE -> Color(0xFFB06BFF)
        EventType.SUMMARY -> Color(0xFF66BB6A)
        else -> Color.Gray
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2A2A3E), RoundedCornerShape(8.dp))
            .clickable(onClick = onTap)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                Modifier
                    .size(8.dp)
                    .background(typeColor, RoundedCornerShape(4.dp))
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(event.title, color = Color.White, fontSize = 13.sp, maxLines = 2)
                if (event.sourceApp.isNotBlank()) {
                    Text(event.sourceApp.substringAfterLast('.'), color = Color.Gray, fontSize = 11.sp)
                }
            }
        }
        TextButton(onClick = onDone, contentPadding = PaddingValues(4.dp)) {
            Text("Done", color = Color(0xFF66BB6A), fontSize = 12.sp)
        }
    }
}
