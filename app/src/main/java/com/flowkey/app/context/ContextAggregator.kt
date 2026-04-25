package com.flowkey.app.context

import com.flowkey.app.data.entities.ContextSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContextAggregator @Inject constructor() {

    private val _current = MutableStateFlow<ContextSnapshot?>(null)
    val current: StateFlow<ContextSnapshot?> = _current

    fun onScreenUpdate(pkg: String, appLabel: String, title: String, text: String) {
        _current.value = ContextSnapshot(
            packageName = pkg,
            appLabel = appLabel,
            windowTitle = title,
            visibleText = text.take(2000),
            clipboardText = _current.value?.clipboardText ?: "",
        )
    }

    fun onClipboardChange(text: String) {
        val prev = _current.value
        if (prev != null) {
            _current.value = prev.copy(clipboardText = text.take(500))
        }
    }

    fun snapshot(): ContextSnapshot? = _current.value
}
