package br.inatel.ogwandroid.services.network.core

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed class GlobalEvent {
    data class RateLimitExceeded(val title: String, val description: String) : GlobalEvent()
}

@Singleton
class GlobalErrorDispatcher @Inject constructor() {
    private val _events = MutableSharedFlow<GlobalEvent>()
    val events = _events.asSharedFlow()

    suspend fun emitRateLimitError(title: String, message: String) {
        _events.emit(GlobalEvent.RateLimitExceeded(title, message))
    }
}
