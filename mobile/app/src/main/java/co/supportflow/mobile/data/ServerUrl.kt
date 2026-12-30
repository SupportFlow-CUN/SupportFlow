package co.supportflow.mobile.data

import java.net.URI

const val DEFAULT_SERVER_URL = "http://localhost:3000"

/** Devuelve la dirección sin espacios ni barra final, o null si no es válida. */
fun normalizeServerUrl(input: String): String? {
    val url = input.trim().trimEnd('/')
    val uri = runCatching { URI(url) }.getOrNull() ?: return null
    val isValid = uri.scheme in setOf("http", "https") && !uri.host.isNullOrBlank()
    return if (isValid) url else null
}