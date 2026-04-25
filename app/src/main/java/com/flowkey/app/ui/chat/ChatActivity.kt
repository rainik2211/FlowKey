package com.flowkey.app.ui.chat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowkey.app.data.entities.EventType
import com.flowkey.app.notifications.EXTRA_EVENT_ID
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChatActivity : ComponentActivity() {

    private val viewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val focusEventId = intent.getLongExtra(EXTRA_EVENT_ID, -1L).takeIf { it >= 0 }
        focusEventId?.let { viewModel.focusEvent(it) }

        setContent {
            FlowKeyChatScreen(
                viewModel = viewModel,
                onBack = { finish() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlowKeyChatScreen(viewModel: ChatViewModel, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(
            containerColor = Color(0xFF0F0F1A),
            topBar = {
                TopAppBar(
                    title = { Text("FlowKey", fontWeight = FontWeight.SemiBold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A1A2E)),
                )
            },
            bottomBar = {
                ChatInputBar(
                    text = inputText,
                    onTextChange = { inputText = it },
                    isLoading = uiState.isLoading,
                    onSend = {
                        if (inputText.isNotBlank()) {
                            viewModel.sendMessage(inputText)
                            inputText = ""
                        }
                    },
                )
            },
        ) { padding ->
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                reverseLayout = false,
            ) {
                items(uiState.timeline, key = { item ->
                    when (item) {
                        is TimelineItem.DayDigest -> "digest_${item.dateLabel}"
                        is TimelineItem.EventCard -> "event_${item.event.id}"
                    }
                }) { item ->
                    when (item) {
                        is TimelineItem.DayDigest -> {
                            DigestCard(
                                dateLabel = item.dateLabel,
                                summary = item.summary,
                                events = item.events,
                                onEventTap = { viewModel.focusEvent(it.id) },
                                onMarkDone = { viewModel.markDone(it) },
                            )
                            // Show inline chat messages for this day
                            item.events
                                .filter { it.type in listOf(EventType.CHAT_USER, EventType.CHAT_AGENT) }
                                .forEach { msg ->
                                    ChatBubble(
                                        text = msg.body.ifBlank { msg.title },
                                        isUser = msg.type == EventType.CHAT_USER,
                                    )
                                }
                        }
                        is TimelineItem.EventCard -> {
                            // Standalone event cards (not in a digest)
                        }
                    }
                }

                if (uiState.isLoading) {
                    item { LoadingBubble() }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(text: String, isUser: Boolean) {
    val bg = if (isUser) Color(0xFF6B3FA0) else Color(0xFF2A2A3E)
    val align = if (isUser) Arrangement.End else Arrangement.Start
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = align) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(bg, MaterialTheme.shapes.medium)
                .padding(12.dp)
        ) {
            Text(text, color = Color.White, fontSize = 14.sp)
        }
    }
}

@Composable
private fun LoadingBubble() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Box(
            modifier = Modifier
                .background(Color(0xFF2A2A3E), MaterialTheme.shapes.medium)
                .padding(12.dp)
        ) {
            Text("...", color = Color.Gray, fontSize = 14.sp)
        }
    }
}

@Composable
private fun ChatInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    isLoading: Boolean,
    onSend: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1A1A2E))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Ask FlowKey...", color = Color.Gray) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF6B3FA0),
                unfocusedBorderColor = Color.Gray,
            ),
            maxLines = 3,
        )
        Spacer(Modifier.width(8.dp))
        IconButton(onClick = onSend, enabled = !isLoading && text.isNotBlank()) {
            Icon(Icons.Default.Send, contentDescription = "Send", tint = Color(0xFF6B3FA0))
        }
    }
}
