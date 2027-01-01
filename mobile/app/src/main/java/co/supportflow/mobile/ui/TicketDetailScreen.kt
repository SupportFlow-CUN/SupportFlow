package co.supportflow.mobile.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import co.supportflow.mobile.data.Ticket
import co.supportflow.mobile.data.TicketHistoryEntry
import co.supportflow.mobile.data.TicketManagement
import co.supportflow.mobile.data.TicketUpdate
import co.supportflow.mobile.data.User

@Composable
fun TicketDetailScreen(
    state: TicketDetailState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    user: User? = null,
    management: TicketManagementState = TicketManagementState(),
    onDraftChange: (TicketUpdate) -> Unit = {},
    onSave: () -> Unit = {},
) {
    BackHandler { if (!management.saving) onBack() }

    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack, enabled = !management.saving) {
                Text("Volver")
            }
            OutlinedButton(
                onClick = onRefresh,
                enabled = state != TicketDetailState.Loading && !management.saving,
            ) {
                Text("Actualizar")
            }
        }

        Text("Detalle de solicitud", style = MaterialTheme.typography.headlineSmall)

        if (state is TicketDetailState.Content) {
            management.message?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
            management.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (state) {
                TicketDetailState.Loading -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator()
                    Text("Cargando detalle...")
                }

                is TicketDetailState.Error -> Column(
                    modifier = Modifier.align(Alignment.Center).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        "No se pudo cargar el detalle.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Text(state.message)
                    Button(onClick = onRefresh) {
                        Text("Reintentar")
                    }
                }

                is TicketDetailState.Content -> {
                    val detail = state.detail
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().testTag("ticket_detail_content"),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (user != null && TicketManagement.canManage(user, detail.ticket)) {
                            item {
                                TicketManagementForm(detail.ticket, management, onDraftChange, onSave)
                            }
                        } else if (user != null) {
                            item {
                                Text(
                                    "Consulta de solo lectura.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        item {
                            TicketInformation(detail.ticket)
                        }
                        item {
                            Text("Historial de actividad", style = MaterialTheme.typography.titleLarge)
                        }
                        if (detail.history.isEmpty()) {
                            item {
                                Text(
                                    "No hay actividad registrada.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            items(detail.history, key = { it.id }) { entry ->
                                HistoryCard(entry)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TicketInformation(ticket: Ticket) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                ticket.code,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(ticket.title, style = MaterialTheme.typography.titleLarge)
            DetailField("Descripción", ticket.description)
            DetailField("Estado", ticket.status)
            DetailField("Prioridad", ticket.priority)
            DetailField("Categoría", ticket.category)
            DetailField("Ubicación", ticket.location)
            DetailField("Solicitante", ticket.requesterName)
            DetailField("Técnico asignado", ticket.technicianName ?: "Sin asignar")
            DetailField("Registro (fecha del servidor)", ticket.createdAt)
            DetailField("Última actualización (fecha del servidor)", ticket.updatedAt)
        }
    }
}

@Composable
private fun DetailField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun HistoryCard(entry: TicketHistoryEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(entry.event, style = MaterialTheme.typography.titleSmall)
            Text(entry.actorName, style = MaterialTheme.typography.bodyMedium)
            Text(
                entry.createdAt,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
