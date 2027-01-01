package co.supportflow.mobile.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import co.supportflow.mobile.data.ApiClient
import co.supportflow.mobile.data.ApiException
import co.supportflow.mobile.data.DEFAULT_SERVER_URL
import co.supportflow.mobile.data.Session
import co.supportflow.mobile.data.normalizeServerUrl
import kotlinx.coroutines.launch

/** Guarda la sesión en memoria y recuerda la dirección del servidor. */
class SessionViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences =
        application.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var serverUrl by mutableStateOf(
        preferences.getString(SERVER_URL_KEY, null) ?: DEFAULT_SERVER_URL,
    )
        private set
    var session by mutableStateOf<Session?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun login(serverInput: String, email: String, password: String) {
        if (isLoading) return
        val url = normalizeServerUrl(serverInput)
        error = when {
            url == null -> "La dirección debe empezar por http:// o https://."
            email.isBlank() || password.isBlank() -> "Escribe el correo y la contraseña."
            else -> null
        }
        if (url == null || error != null) return

        isLoading = true
        viewModelScope.launch {
            try {
                session = ApiClient(url).login(email.trim(), password)
                serverUrl = url
                preferences.edit().putString(SERVER_URL_KEY, url).apply()
            } catch (exception: ApiException) {
                error = exception.message
            } finally {
                isLoading = false
            }
        }
    }

    /** Ignora respuestas tardías de una sesión que ya no está activa. */
    fun expireSession(token: String): Boolean {
        if (session?.token != token) return false
        session = null
        error = "Tu sesión ha vencido. Inicia sesión nuevamente."
        return true
    }

    fun logout() {
        val token = session?.token ?: return
        session = null
        error = null
        viewModelScope.launch {
            try {
                ApiClient(serverUrl, token).logout()
            } catch (_: ApiException) {
                // La sesión local ya se cerró; la del servidor expira sola.
            }
        }
    }

    private companion object {
        const val SERVER_URL_KEY = "server_url"
    }
}