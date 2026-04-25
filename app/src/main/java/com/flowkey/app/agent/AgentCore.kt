package com.flowkey.app.agent

import com.flowkey.app.context.ContextAggregator
import com.flowkey.app.data.entities.AgentEvent
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AgentCore @Inject constructor(
    private val aggregator: ContextAggregator,
    private val intentDetector: IntentDetector,
    private val distractionMonitor: DistractionMonitor,
) {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private val _nudgeFlow = MutableStateFlow<AgentEvent?>(null)
    val nudgeFlow: StateFlow<AgentEvent?> = _nudgeFlow

    private var activePackage = ""

    fun start() {
        scope.launch {
            aggregator.current.collectLatest { snapshot ->
                snapshot ?: return@collectLatest
                intentDetector.process(
                    packageName = snapshot.packageName,
                    visibleText = snapshot.visibleText,
                    clipboardText = snapshot.clipboardText,
                )
            }
        }

        // Check distraction every 5 minutes
        scope.launch {
            while (isActive) {
                delay(5 * 60 * 1_000L)
                val nudge = distractionMonitor.checkAndNudge()
                if (nudge != null) _nudgeFlow.value = nudge
            }
        }
    }

    fun stop() {
        scope.coroutineContext.cancelChildren()
    }

    fun onKeyboardOpen(packageName: String) {
        activePackage = packageName
    }

    fun onKeyboardClose() {
        activePackage = ""
    }
}
