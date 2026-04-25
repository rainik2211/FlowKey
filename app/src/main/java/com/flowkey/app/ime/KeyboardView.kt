package com.flowkey.app.ime

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ROW1 = listOf("q","w","e","r","t","y","u","i","o","p")
private val ROW2 = listOf("a","s","d","f","g","h","j","k","l")
private val ROW3 = listOf("⇧","z","x","c","v","b","n","m","⌫")
private val ROW4 = listOf("?123",",","     ",".","\n")

private val KEY_BG = Color(0xFF2C2C3E)
private val SPECIAL_KEY_BG = Color(0xFF1A1A2E)
private val KEY_TEXT = Color(0xFFEEEEFF)

@Composable
fun KeyboardView(
    stripItems: List<StripItem>,
    onChar: (String) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
    onOpenAgent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var capsOn by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    fun press(key: String) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        when (key) {
            "⌫" -> onBackspace()
            "\n" -> onEnter()
            "⇧" -> capsOn = !capsOn
            "?123" -> { /* TODO: switch to number layout */ }
            "     " -> onChar(" ")
            else -> {
                onChar(if (capsOn) key.uppercase() else key)
                if (capsOn) capsOn = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF12121E)),
    ) {
        AgentStrip(items = stripItems)

        Spacer(Modifier.height(4.dp))

        listOf(ROW1, ROW2, ROW3, ROW4).forEach { row ->
            KeyRow(
                keys = row,
                capsOn = capsOn,
                onKey = ::press,
                onOpenAgent = onOpenAgent,
            )
            Spacer(Modifier.height(4.dp))
        }

        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun KeyRow(
    keys: List<String>,
    capsOn: Boolean,
    onKey: (String) -> Unit,
    onOpenAgent: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        keys.forEach { key ->
            val isWide = key == "     " || key == "?123" || key == "⇧" || key == "⌫" || key == "\n"
            val weight = when (key) {
                "     " -> 3f
                "⇧", "⌫" -> 1.5f
                "\n" -> 1.5f
                else -> 1f
            }
            KeyButton(
                label = when (key) {
                    "\n" -> "↵"
                    "⇧" -> if (capsOn) "⇪" else "⇧"
                    else -> key.trim().let { if (capsOn && it.length == 1) it.uppercase() else it }
                },
                bg = if (isWide) SPECIAL_KEY_BG else KEY_BG,
                modifier = Modifier.weight(weight),
                onClick = { onKey(key) },
            )
        }

        // Agent button at the end of space row only
        if (keys === ROW4) {
            KeyButton(
                label = "✦",
                bg = Color(0xFF6B3FA0),
                modifier = Modifier.weight(1f),
                onClick = onOpenAgent,
            )
        }
    }
}

@Composable
private fun KeyButton(
    label: String,
    bg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .background(bg, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = KEY_TEXT,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
        )
    }
}
