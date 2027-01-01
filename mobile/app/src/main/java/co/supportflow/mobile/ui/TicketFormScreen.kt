package co.supportflow.mobile.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import co.supportflow.mobile.data.TicketDraft

@Composable
fun TicketFormScreen(
    viewModel: TicketFormViewModel,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val draft = viewModel.draft
    val errors = viewModel.errors
    val enabled = !viewModel.isSubmitting
    val createdId = viewModel.createdId
    val focusManager = LocalFocusManager.current

    BackHandler {
        viewModel.close()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (createdId != null) {
            Text(
                "Solicitud registrada",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )

            Text("Tu solicitud #$createdId fue creada correctamente.")

            Button(
                onClick = viewModel::close,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Volver al inicio")
            }
        } else {
            TextButton(
                onClick = viewModel::close,
                enabled = enabled,
            ) {
                Text("‹ Volver")
            }

            Text(
                "Nueva solicitud",
                style = MaterialTheme.typography.headlineMedium,
            )

            Text("Completa todos los campos obligatorios.")

            TicketTextField(
                label = "Título",
                value = draft.title,
                onChange = {
                    viewModel.updateDraft(viewModel.draft.copy(title = it))
                },
                error = errors["title"],
                maximum = 120,
                enabled = enabled,
            )

            TicketTextField(
                label = "Descripción",
                value = draft.description,
                onChange = {
                    viewModel.updateDraft(viewModel.draft.copy(description = it))
                },
                error = errors["description"],
                maximum = 1000,
                enabled = enabled,
                lines = 3,
            )

            TicketChoiceField(
                label = "Categoría",
                value = draft.category,
                options = TicketDraft.CATEGORIES,
                onChange = {
                    viewModel.updateDraft(viewModel.draft.copy(category = it))
                },
                error = errors["category"],
                enabled = enabled,
            )

            TicketTextField(
                label = "Ubicación",
                value = draft.location,
                onChange = {
                    viewModel.updateDraft(viewModel.draft.copy(location = it))
                },
                error = errors["location"],
                maximum = 100,
                enabled = enabled,
            )

            TicketChoiceField(
                label = "Prioridad",
                value = draft.priority,
                options = TicketDraft.PRIORITIES,
                onChange = {
                    viewModel.updateDraft(viewModel.draft.copy(priority = it))
                },
                error = errors["priority"],
                enabled = enabled,
            )

            viewModel.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    focusManager.clearFocus()
                    onSubmit()
                },
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
            ) {
                Text(
                    if (viewModel.isSubmitting) "Registrando..."
                    else "Registrar solicitud"
                )
            }
        }
    }
}

@Composable
private fun TicketTextField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    error: String?,
    maximum: Int,
    enabled: Boolean,
    lines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text("$label *") },
        enabled = enabled,
        isError = error != null,
        singleLine = lines == 1,
        minLines = lines,
        maxLines = if (lines == 1) 1 else 5,
        supportingText = {
            Text(error ?: "${value.length}/$maximum")
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun TicketChoiceField(
    label: String,
    value: String,
    options: List<String>,
    onChange: (String) -> Unit,
    error: String?,
    enabled: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(
            "$label *",
            style = MaterialTheme.typography.labelLarge,
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { expanded = true },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(value.ifBlank { "Seleccionar $label" })
                    Text("▾")
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onChange(option)
                            expanded = false
                        },
                    )
                }
            }
        }

        error?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}