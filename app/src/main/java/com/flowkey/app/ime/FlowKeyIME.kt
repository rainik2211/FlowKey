package com.flowkey.app.ime

import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.*
import androidx.compose.ui.platform.AbstractComposeView
import androidx.lifecycle.*
import com.flowkey.app.agent.AgentCore
import com.flowkey.app.ui.chat.ChatActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class FlowKeyIME : InputMethodService(), LifecycleOwner, ViewModelStoreOwner {

    @Inject lateinit var agentCore: AgentCore

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val vmStore = ViewModelStore()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private var stripItems by mutableStateOf(emptyList<StripItem>())
    private var isSecureField = false

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = vmStore

    override fun onCreate() {
        super.onCreate()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        observeAgentNudges()
    }

    override fun onCreateInputView(): View {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        return object : AbstractComposeView(this) {
            @Composable
            override fun Content() {
                KeyboardView(
                    stripItems = stripItems,
                    onChar = ::commitChar,
                    onBackspace = ::commitBackspace,
                    onEnter = ::commitEnter,
                    onOpenAgent = ::openChatActivity,
                )
            }
        }
    }

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        isSecureField = isPasswordField(info)
        if (!isSecureField) {
            agentCore.onKeyboardOpen(info.packageName ?: "")
        }
        // Clear nudges when switching to a secure field
        if (isSecureField) stripItems = emptyList()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        if (!isSecureField) {
            agentCore.onKeyboardClose()
        }
    }

    private fun commitChar(char: String) {
        currentInputConnection?.commitText(char, 1)
    }

    private fun commitBackspace() {
        currentInputConnection?.deleteSurroundingText(1, 0)
    }

    private fun commitEnter() {
        currentInputConnection?.commitText("\n", 1)
    }

    private fun openChatActivity() {
        val intent = Intent(this, ChatActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(intent)
    }

    private fun observeAgentNudges() {
        scope.launch {
            agentCore.nudgeFlow.collect { nudge ->
                if (!isSecureField && nudge != null) {
                    stripItems = listOf(
                        StripItem(
                            id = "nudge_${nudge.id}",
                            label = nudge.title,
                            isNudge = true,
                            onClick = { openChatActivity() },
                            onDismiss = { stripItems = emptyList() },
                        )
                    )
                }
            }
        }
    }

    private fun isPasswordField(info: EditorInfo): Boolean {
        val variation = info.inputType and InputType.TYPE_MASK_VARIATION
        return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD ||
            info.inputType == InputType.TYPE_NULL
    }

    override fun onDestroy() {
        scope.cancel()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        vmStore.clear()
        super.onDestroy()
    }
}
