package co.supportflow.mobile.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.supportflow.mobile.data.ApiClient
import co.supportflow.mobile.data.ApiException
import co.supportflow.mobile.data.TicketDraft
import kotlinx.coroutines.launch

class TicketFormViewModel : ViewModel() {

    var isOpen by mutableStateOf(false)
        private set

    var draft by mutableStateOf(TicketDraft())
        private set

    var errors by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    var createdId by mutableStateOf<Long?>(null)
        private set

    fun open() {
        if (isSubmitting) return
        reset()
        isOpen = true
    }

    fun close() {
        if (isSubmitting) return
        isOpen = false
        reset()
    }

    private fun reset() {
        draft = TicketDraft()
        errors = emptyMap()
        error = null
        createdId = null
    }

    fun updateDraft(value: TicketDraft) {
        if (isSubmitting || createdId != null) return
        draft = value
        if (errors.isNotEmpty()) {
            errors = draft.validationErrors()
        }
        error = null
    }

    fun submit(serverUrl: String, token: String) {
        if (!isOpen || isSubmitting || createdId != null) return

        val ticket = draft.normalized()
        errors = ticket.validationErrors()
        error = null

        if (errors.isNotEmpty()) return

        isSubmitting = true

        viewModelScope.launch {
            try {
                createdId = ApiClient(serverUrl, token)
                    .createTicket(ticket)
            } catch (exception: ApiException) {
                error = exception.message
            } finally {
                isSubmitting = false
            }
        }
    }
}