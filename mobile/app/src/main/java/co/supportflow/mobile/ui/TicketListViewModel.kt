package co.supportflow.mobile.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.supportflow.mobile.data.ApiClient
import co.supportflow.mobile.data.ApiException
import co.supportflow.mobile.data.Ticket
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed interface TicketListState {
    data object Loading : TicketListState
    data class Content(val tickets: List<Ticket>) : TicketListState
    data class Error(val message: String) : TicketListState
}

/** Carga el listado de la sesión actual; nunca conserva datos al cerrar sesión. */
class TicketListViewModel : ViewModel() {
    var state by mutableStateOf<TicketListState>(TicketListState.Loading)
        private set

    private var loadJob: Job? = null

    fun load(serverUrl: String, token: String, onSessionExpired: (String) -> Unit) {
        loadJob?.cancel()
        state = TicketListState.Loading
        loadJob = viewModelScope.launch {
            state = try {
                TicketListState.Content(ApiClient(serverUrl, token).listTickets())
            } catch (exception: ApiException) {
                if (exception.isUnauthorized) {
                    onSessionExpired(token)
                    return@launch
                }
                TicketListState.Error(exception.message ?: "No se pudo cargar el listado.")
            }
        }
    }

    fun clear() {
        loadJob?.cancel()
        loadJob = null
        state = TicketListState.Loading
    }
}
