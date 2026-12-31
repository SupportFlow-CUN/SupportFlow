package co.supportflow.mobile.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.supportflow.mobile.data.ApiClient
import co.supportflow.mobile.data.ApiException
import co.supportflow.mobile.data.TicketDetail
import co.supportflow.mobile.data.TicketManagement
import co.supportflow.mobile.data.TicketUpdate
import co.supportflow.mobile.data.User
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed interface TicketDetailState {
    data object Loading : TicketDetailState
    data class Content(val detail: TicketDetail) : TicketDetailState
    data class Error(val message: String) : TicketDetailState
}

data class TicketManagementState(
    val draft: TicketUpdate = TicketUpdate(),
    val saving: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val needsRefresh: Boolean = false,
)

class TicketDetailViewModel : ViewModel() {
    var selectedId by mutableStateOf<Long?>(null)
        private set

    var state by mutableStateOf<TicketDetailState>(TicketDetailState.Loading)
        private set

    var management by mutableStateOf(TicketManagementState())
        private set

    private var loadJob: Job? = null
    private var saveJob: Job? = null

    fun open(id: Long, serverUrl: String, token: String, onSessionExpired: (String) -> Unit) {
        if (management.saving) return
        management = TicketManagementState()
        selectedId = id
        refresh(serverUrl, token, onSessionExpired)
    }

    fun refresh(serverUrl: String, token: String, onSessionExpired: (String) -> Unit) {
        if (management.saving) return
        val id = selectedId ?: return
        loadJob?.cancel()
        state = TicketDetailState.Loading
        loadJob = viewModelScope.launch {
            try {
                val detail = ApiClient(serverUrl, token).getTicket(id)
                // Si el guardado era incierto, no reenviar una nota que quizá ya existe.
                management = if (management.needsRefresh) {
                    TicketManagementState()
                } else {
                    val draft = management.draft
                    TicketManagementState(
                        draft = draft.copy(
                            status = draft.status?.takeIf {
                                it in TicketManagement.allowedTransitions(detail.ticket.status)
                            },
                        ),
                    )
                }
                state = TicketDetailState.Content(detail)
            } catch (exception: ApiException) {
                if (exception.isUnauthorized) {
                    onSessionExpired(token)
                    return@launch
                }
                state = TicketDetailState.Error(exception.message ?: "No se pudo cargar el detalle.")
            }
        }
    }

    fun updateDraft(draft: TicketUpdate) {
        if (management.saving || management.needsRefresh) return
        management = management.copy(draft = draft, message = null, error = null)
    }

    fun save(user: User, serverUrl: String, token: String, onSessionExpired: (String) -> Unit) {
        if (management.saving || management.needsRefresh) return
        val detail = (state as? TicketDetailState.Content)?.detail ?: return
        val id = selectedId ?: return
        if (id != detail.ticket.id || !TicketManagement.canManage(user, detail.ticket)) return

        val update = management.draft.normalized(detail.ticket.status)
        update.validationError(detail.ticket.status)?.let {
            management = management.copy(error = it, message = null)
            return
        }

        management = management.copy(saving = true, message = null, error = null)
        saveJob = viewModelScope.launch {
            val api = ApiClient(serverUrl, token)
            try {
                val updated = api.updateTicket(id, detail.ticket.status, update)
                // El PATCH ya se confirmó. No se debe reenviar, aunque falle la consulta siguiente.
                management = management.copy(draft = TicketUpdate())
                state = TicketDetailState.Content(detail.copy(ticket = updated))
                try {
                    state = TicketDetailState.Content(api.getTicket(id))
                    management = management.copy(message = "Cambios guardados correctamente.")
                } catch (exception: ApiException) {
                    if (exception.isUnauthorized) {
                        onSessionExpired(token)
                        return@launch
                    }
                    management = management.copy(
                        message = "Cambios guardados correctamente.",
                        error = "No se pudo actualizar el historial. Pulsa Actualizar para consultarlo.",
                        needsRefresh = true,
                    )
                }
            } catch (exception: ApiException) {
                if (exception.isUnauthorized) {
                    onSessionExpired(token)
                    return@launch
                }
                management = management.copy(
                    error = (exception.message ?: "No se pudo guardar.") +
                        " Actualiza el detalle y revisa el historial antes de volver a guardar. " +
                        "Si la nota no aparece, escríbela nuevamente.",
                    needsRefresh = true,
                )
            } finally {
                management = management.copy(saving = false)
            }
        }
    }

    fun close() {
        if (management.saving) return
        clear()
    }

    /** Descarta datos y solicitudes en curso al finalizar la sesión. */
    fun clear() {
        loadJob?.cancel()
        saveJob?.cancel()
        loadJob = null
        saveJob = null
        selectedId = null
        state = TicketDetailState.Loading
        management = TicketManagementState()
    }
}
