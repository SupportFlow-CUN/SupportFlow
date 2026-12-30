package co.supportflow.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import co.supportflow.mobile.data.User

/** Pantalla provisional: el issue #10 agrega aquí el listado de solicitudes. */
@Composable
fun HomeScreen(
    user: User,
    onLogout: () -> Unit,
    onCreateTicket: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            "Hola, ${user.name}",
            style = MaterialTheme.typography.headlineMedium,
        )

        Text("Rol: ${roleLabel(user.role)}")

        Button(
            onClick = onCreateTicket,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("+ Nueva solicitud")
        }

        OutlinedButton(onClick = onLogout) {
            Text("Cerrar sesión")
        }
    }
}

private fun roleLabel(role: String): String = when (role) {
    "admin" -> "Administrador"
    "technician" -> "Técnico"
    else -> "Solicitante"
}