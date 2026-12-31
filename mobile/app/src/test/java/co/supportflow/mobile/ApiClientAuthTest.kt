package co.supportflow.mobile

import co.supportflow.mobile.data.ApiClient
import co.supportflow.mobile.data.ApiException
import co.supportflow.mobile.data.User
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

/** Prueba el inicio y el cierre de sesión contra un servidor HTTP simulado. */
class ApiClientAuthTest {
    private val server = MockWebServer()
    private lateinit var serverUrl: String

    @Before
    fun startServer() {
        server.start()
        serverUrl = server.url("/").toString().trimEnd('/')
    }

    @After
    fun stopServer() {
        server.shutdown()
    }

    @Test
    fun loginReturnsTheSession() {
        respond(
            200,
            """{"token":"abc123","user":{"id":1,"name":"Ana","email":"ana@techdesk.test","role":"admin"}}""",
        )

        val session = runBlocking { ApiClient(serverUrl).login("ana@techdesk.test", "Clave123") }

        assertEquals("abc123", session.token)
        assertEquals(User(1, "Ana", "ana@techdesk.test", "admin"), session.user)
    }

    @Test
    fun loginSendsTheCredentialsWithoutToken() {
        respond(200, """{"token":"t","user":{"id":1,"name":"A","email":"a@b.c","role":"admin"}}""")

        runBlocking { ApiClient(serverUrl).login("ana@techdesk.test", "Clave123") }

        val request = server.takeRequest()
        val body = JSONObject(request.body.readUtf8())
        assertEquals("POST /api/login", "${request.method} ${request.path}")
        assertEquals("ana@techdesk.test", body.getString("email"))
        assertEquals("Clave123", body.getString("password"))
        assertNull(request.getHeader("Authorization"))
    }

    @Test
    fun wrongCredentialsShowTheServerMessage() {
        respond(401, """{"error":"Credenciales incorrectas."}""")

        assertLoginFails("Credenciales incorrectas.")
    }

    @Test
    fun blockedAccountShowsTheServerMessage() {
        val message = "Demasiados intentos fallidos. Intenta de nuevo en 15 minutos."
        respond(429, """{"error":"$message"}""")

        assertLoginFails(message)
    }

    @Test
    fun unavailableServerShowsAConnectionError() {
        server.shutdown()

        assertLoginFails("No se pudo conectar con el servidor. Revisa la dirección y la red.")
    }

    @Test
    fun anotherServerIsNotAcceptedAsSupportFlow() {
        respond(200, "<html></html>")

        assertLoginFails("La dirección no corresponde a un servidor de SupportFlow.")
    }

    @Test
    fun logoutSendsTheSessionToken() {
        respond(200, """{"ok":true}""")

        runBlocking { ApiClient(serverUrl, "abc123").logout() }

        val request = server.takeRequest()
        assertEquals("POST /api/logout", "${request.method} ${request.path}")
        assertEquals("Bearer abc123", request.getHeader("Authorization"))
    }

    private fun respond(status: Int, body: String) {
        server.enqueue(MockResponse().setResponseCode(status).setBody(body))
    }

    private fun assertLoginFails(expectedMessage: String) {
        val error = assertThrows(ApiException::class.java) {
            runBlocking { ApiClient(serverUrl).login("ana@techdesk.test", "Clave123") }
        }
        assertEquals(expectedMessage, error.message)
    }
}
