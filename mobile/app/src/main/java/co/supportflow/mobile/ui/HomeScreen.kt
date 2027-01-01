package co.supportflow.mobile.ui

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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import co.supportflow.mobile.data.Ticket
import co.supportflow.mobile.data.User

@Composable
fun HomeScreen(
    user: User,
    state: TicketListState,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    onCreateTicket: () -> Unit,
    onOpenTicket: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            "Hola, ${user.name}",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            roleLabel(user.role),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = onCreateTicket,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("+ Nueva solicitud")
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onRefresh,
                enabled = state != TicketListState.Loading,
                modifier = Modifier.weight(1f),
            ) {
                Text("Actualizar")
            }
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.weight(1f),
            ) {
                Text("Cerrar sesión")
            }
        }

        Text("Solicitudes", style = MaterialTheme.typography.titleLarge)

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            when (state) {
                TicketListState.Loading -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator()
                    Text("Cargando solicitudes...")
                }

                is TicketListState.Error -> Column(
                    modifier = Modifier.align(Alignment.Center).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        "No se pudieron cargar las solicitudes.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(state.message)
                    Button(onClick = onRefresh) {
                        Text("Reintentar")
                    }
                }

                is TicketListState.Content -> if (state.tickets.isEmpty()) {
                    Text(
                        "No hay solicitudes registradas.",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            val count = state.tickets.size
                            Text(
                                if (count == 1) "1 solicitud" else "$count solicitudes",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        items(state.tickets, key = { it.id }) { ticket ->
                            TicketCard(ticket, onClick = { onOpenTicket(ticket.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TicketCard(ticket: Ticket, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                ticket.code,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(ticket.title, style = MaterialTheme.typography.titleMedium)
            Text(
                "${ticket.category} · ${ticket.location}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Prioridad: ${ticket.priority}", style = MaterialTheme.typography.bodySmall)
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        ticket.status,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
            Text(
                "Técnico: ${ticket.technicianName ?: "Sin asignar"}",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                "Ver detalle",
                modifier = Modifier.align(Alignment.End),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun roleLabel(role: String): String = when (role) {
    "admin" -> "Administrador"
    "technician" -> "Técnico"
    else -> "Solicitante"
}
