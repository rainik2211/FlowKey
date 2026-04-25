package com.flowkey.app.ui.settings

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowkey.app.services.AgentForegroundService
import com.flowkey.app.services.FlowKeyAccessibility
import com.flowkey.app.services.FlowKeyNotificationListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startForegroundService(Intent(this, AgentForegroundService::class.java))
        setContent { PermissionsSetupScreen() }
    }
}

@Composable
fun PermissionsSetupScreen() {
    val ctx = LocalContext.current

    MaterialTheme(colorScheme = darkColorScheme()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F0F1A))
        ) {
            LazyColumn(
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Text(
                        "FlowKey Setup",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Enable the permissions below to activate your AI keyboard agent.",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                item {
                    PermissionCard(
                        title = "Enable Keyboard",
                        description = "Set FlowKey as your default keyboard in system settings.",
                        buttonLabel = "Open Keyboard Settings",
                        onClick = {
                            ctx.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            })
                        }
                    )
                }

                item {
                    PermissionCard(
                        title = "Accessibility Service",
                        description = "Allows FlowKey to read screen content to detect tasks. Never reads passwords.",
                        buttonLabel = "Open Accessibility Settings",
                        onClick = {
                            ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            })
                        }
                    )
                }

                item {
                    PermissionCard(
                        title = "Notification Access",
                        description = "Allows FlowKey to read notifications to detect tasks from messages.",
                        buttonLabel = "Open Notification Settings",
                        onClick = {
                            ctx.startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS").apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            })
                        }
                    )
                }

                item {
                    PermissionCard(
                        title = "App Usage Access",
                        description = "Allows FlowKey to detect when you're spending too long on low-priority apps.",
                        buttonLabel = "Open Usage Access Settings",
                        onClick = {
                            ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            })
                        }
                    )
                }

                item {
                    PermissionCard(
                        title = "Calendar Access",
                        description = "Allows FlowKey to show upcoming events as context for your tasks.",
                        buttonLabel = "Grant Calendar Permission",
                        onClick = {
                            (ctx as? ComponentActivity)?.requestPermissions(
                                arrayOf(android.Manifest.permission.READ_CALENDAR), 1001
                            )
                        }
                    )
                }

                item {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            ctx.startActivity(
                                Intent("com.flowkey.OPEN_CHAT").apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B3FA0)),
                    ) {
                        Text("Open FlowKey Agent", modifier = Modifier.padding(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    buttonLabel: String,
    onClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(4.dp))
            Text(description, color = Color.Gray, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onClick,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF6B3FA0)),
            ) {
                Text(buttonLabel, fontSize = 13.sp)
            }
        }
    }
}
