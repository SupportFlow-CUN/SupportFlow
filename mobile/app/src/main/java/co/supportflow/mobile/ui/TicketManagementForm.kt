package co.supportflow.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import co.supportflow.mobile.data.Ticket
import co.supportflow.mobile.data.TicketManagement
import co.supportflow.mobile.data.TicketUpdate

@Composable
fun TicketManagementForm(
    ticket: Ticket,
    management: TicketManagementState,
    onDraftChange: (TicketUpdate) -> Unit,
    onSave: () -> Unit,
) {
    if (ticket.status == "Cerrada") return

    val draft = management.draft
    val enabled = !management.saving && !management.needsRefresh
    val transitions = TicketManagement.allowedTransitions(ticket.status)
    val noteTooLong = draft.note.trim().length > TicketUpdate.MAX_NOTE_LENGTH
    val focusManager = LocalFocusManager.current
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("ticket_management_form"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Gestión de solicitud", style = MaterialTheme.typography.titleLarge)
            Text("Estado actual: ${ticket.status}")
            if (transitions.isNotEmpty()) {
                Text("Nuevo estado", style = MaterialTheme.typography.labelLarge)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expanded = true },
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth().testTag("ticket_update_status"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(draft.status ?: "Sin cambiar")
                            Text("▾")
                        }
                    }
                    DropdownMenu(
                        expanded = expanded && enabled,
                        onDismissRequest = { expanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Sin cambiar") },
                            onClick = {
                                onDraftChange(draft.copy(status = null))
                                expanded = false
                            },
                        )
                        transitions.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status) },
                                onClick = {
                                    onDraftChange(draft.copy(status = status))
                                    expanded = false
                                },
                            )
                        }
                    }
                }
            } else {
                Text("No hay cambios de estado disponibles.")
            }

            OutlinedTextField(
                value = draft.note,
                onValueChange = { onDraftChange(draft.copy(note = it)) },
                label = { Text("Nota de seguimiento (opcional)") },
                enabled = enabled,
                isError = noteTooLong,
                minLines = 2,
                maxLines = 4,
                supportingText = {
                    Text(
                        if (noteTooLong) "La nota no puede superar los 500 caracteres."
                        else "${draft.note.trim().length}/${TicketUpdate.MAX_NOTE_LENGTH}",
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("ticket_update_note"),
            )

            Button(
                onClick = {
                    focusManager.clearFocus()
                    onSave()
                },
                enabled = enabled && draft.validationError(ticket.status) == null,
                modifier = Modifier.fillMaxWidth().testTag("ticket_update_save"),
            ) {
                Text(if (management.saving) "Guardando..." else "Guardar cambios")
            }
        }
    }
}
