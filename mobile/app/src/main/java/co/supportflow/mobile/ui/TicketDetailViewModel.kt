package co.supportflow.mobile.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.supportflow.mobile.data.ApiClient
import co.supportflow.mobile.data.ApiException
import co.supportflow.mobile.data.TicketDetail
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed interface TicketDetailState {
    data object Loading : TicketDetailState
    data class Content(val detail: TicketDetail) : TicketDetailState
    data class Error(val message: String) : TicketDetailState
}

class TicketDetailViewModel : ViewModel() {
    var selectedId by mutableStateOf<Long?>(null)
        private set

    var state by mutableStateOf<TicketDetailState>(TicketDetailState.Loading)
        private set

    private var loadJob: Job? = null

    fun open(id: Long, serverUrl: String, token: String) {
        selectedId = id
        refresh(serverUrl, token)
    }

    fun refresh(serverUrl: String, token: String) {
        val id = selectedId ?: return
        loadJob?.cancel()
        state = TicketDetailState.Loading
        loadJob = viewModelScope.launch {
            state = try {
                TicketDetailState.Content(ApiClient(serverUrl, token).getTicket(id))
            } catch (exception: ApiException) {
                TicketDetailState.Error(exception.message ?: "No se pudo cargar el detalle.")
            }
        }
    }

    fun close() {
        loadJob?.cancel()
        loadJob = null
        selectedId = null
        state = TicketDetailState.Loading
    }
}
