package co.supportflow.mobile.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class DemoAccount(val label: String, val email: String, val password: String)

// Las mismas cuentas de demostración que muestra la web.
private val demoAccounts = listOf(
    DemoAccount("Admin", "admin@techdesk.test", "DemoAdmin123"),
    DemoAccount("Técnico", "tecnico@techdesk.test", "DemoTec123"),
    DemoAccount("Docente", "docente@techdesk.test", "DemoDoc123"),
)

@Composable
fun LoginScreen(
    initialServerUrl: String,
    isLoading: Boolean,
    error: String?,
    onLogin: (serverUrl: String, email: String, password: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var serverUrl by rememberSaveable { mutableStateOf(initialServerUrl) }
    var email by rememberSaveable { mutableStateOf("") }
    // Sin rememberSaveable para no guardar la contraseña en el estado del sistema.
    var password by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        BrandHeader()
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Iniciar sesión", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(
                "Accede con tu cuenta de SupportFlow.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LabeledField(
                label = "Correo electrónico",
                value = email,
                onValueChange = { email = it },
                placeholder = "usuario@institucion.edu",
                keyboardType = KeyboardType.Email,
            )
            LabeledField(
                label = "Contraseña",
                value = password,
                onValueChange = { password = it },
                placeholder = "Tu contraseña",
                keyboardType = KeyboardType.Password,
            )
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = { onLogin(serverUrl, email, password) },
                enabled = !isLoading,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text(if (isLoading) "Ingresando..." else "Ingresar", fontSize = 16.sp)
            }
            Column {
                ExpandableSection("Acceso de demostración") {
                    DemoAccountButtons { account ->
                        email = account.email
                        password = account.password
                    }
                }
                ExpandableSection("Configurar servidor") {
                    LabeledField(
                        label = "Dirección del servidor",
                        value = serverUrl,
                        onValueChange = { serverUrl = it },
                        placeholder = "http://10.0.2.2:3000",
                        keyboardType = KeyboardType.Uri,
                    )
                }
            }
        }
    }
}

@Composable
private fun DemoAccountButtons(onSelect: (DemoAccount) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        demoAccounts.forEach { account ->
            OutlinedButton(
                onClick = { onSelect(account) },
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Text(account.label, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}