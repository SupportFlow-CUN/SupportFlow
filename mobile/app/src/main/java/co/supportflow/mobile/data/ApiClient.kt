package co.supportflow.mobile.data

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

data class User(val id: Int, val name: String, val email: String, val role: String)

data class Session(val token: String, val user: User)

/** Error con un mensaje listo para mostrar al usuario. */
class ApiException(message: String, val statusCode: Int? = null) : Exception(message) {
    val isUnauthorized: Boolean
        get() = statusCode == 401
}

class ApiClient(private val serverUrl: String, private val token: String? = null) {

    suspend fun login(email: String, password: String): Session {
        val credentials = JSONObject().put("email", email).put("password", password)
        val response = request("POST", "/api/login", credentials)
        try {
            val json = JSONObject(response)
            val user = json.getJSONObject("user")
            return Session(
                token = json.getString("token"),
                user = User(
                    id = user.getInt("id"),
                    name = user.getString("name"),
                    email = user.getString("email"),
                    role = user.getString("role"),
                ),
            )
        } catch (_: JSONException) {
            throw ApiException("La dirección no corresponde a un servidor de SupportFlow.")
        }
    }

    suspend fun createTicket(draft: TicketDraft): Long {
        val ticket = draft.normalized()

        val validationError = ticket.validationErrors().values.firstOrNull()
        if (validationError != null) {
            throw ApiException(validationError)
        }

        val body = JSONObject()
            .put("title", ticket.title)
            .put("description", ticket.description)
            .put("category", ticket.category)
            .put("location", ticket.location)
            .put("priority", ticket.priority)

        val response = request("POST", "/api/tickets", body)

        return try {
            JSONObject(response).getLong("id")
        } catch (_: JSONException) {
            throw ApiException(
                "No se pudo confirmar el registro. Consulta la web antes de volver a enviar."
            )
        }
    }

    suspend fun listTickets(): List<Ticket> {
        val response = request("GET", "/api/tickets")
        return try {
            TicketJson.list(response)
        } catch (_: JSONException) {
            throw ApiException("No se pudo interpretar el listado de solicitudes.")
        }
    }

    suspend fun getTicket(id: Long): TicketDetail {
        val response = request("GET", "/api/tickets/$id")
        return try {
            TicketJson.detail(response)
        } catch (_: JSONException) {
            throw ApiException("No se pudo interpretar el detalle de la solicitud.")
        }
    }

    suspend fun updateTicket(id: Long, currentStatus: String, update: TicketUpdate): Ticket {
        val normalized = update.normalized(currentStatus)
        normalized.validationError(currentStatus)?.let { throw ApiException(it) }

        val response = request("PATCH", "/api/tickets/$id", TicketJson.updateBody(normalized))
        return try {
            TicketJson.single(response)
        } catch (_: JSONException) {
            throw ApiException(
                "No se pudo confirmar la actualización. Actualiza el detalle antes de volver a guardar."
            )
        }
    }

    suspend fun logout() {
        request("POST", "/api/logout")
    }


    /** Envía una petición y devuelve el JSON de la respuesta como texto. */
    suspend fun request(method: String, path: String, body: JSONObject? = null): String =
        withContext(Dispatchers.IO) {
            try {
                send(method, path, body)
            } catch (_: IOException) {
                throw ApiException("No se pudo conectar con el servidor. Revisa la dirección y la red.")
            }
        }

    private fun send(method: String, path: String, body: JSONObject?): String {
        val connection = URL(serverUrl + path).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            token?.let { connection.setRequestProperty("Authorization", "Bearer $it") }
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use { it.write(body.toString().toByteArray()) }
            }

            val statusCode = connection.responseCode
            val isSuccess = statusCode in 200..299
            val stream = if (isSuccess) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (!isSuccess) throw ApiException(errorMessage(text), statusCode)
            return text
        } finally {
            connection.disconnect()
        }
    }

    private fun errorMessage(response: String): String =
        try {
            JSONObject(response).getString("error")
        } catch (_: JSONException) {
            "El servidor respondió con un error."
        }

    private companion object {
        const val TIMEOUT_MS = 10_000
    }
}