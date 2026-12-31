package co.supportflow.mobile

import android.app.Application
import android.content.Context
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import co.supportflow.mobile.data.TicketDraft
import co.supportflow.mobile.data.TicketUpdate
import co.supportflow.mobile.data.User
import co.supportflow.mobile.ui.SessionViewModel
import co.supportflow.mobile.ui.TicketDetailState
import co.supportflow.mobile.ui.TicketDetailViewModel
import co.supportflow.mobile.ui.TicketFormViewModel
import co.supportflow.mobile.ui.TicketListState
import co.supportflow.mobile.ui.TicketListViewModel
import java.io.Closeable
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionExpiryTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @Test
    fun authenticatedList401EndsOnlyCurrentSession() {
        val app = instrumentation.targetContext.applicationContext as Application
        val preferences = app.getSharedPreferences("settings", Context.MODE_PRIVATE)
        val previousUrl = preferences.getString("server_url", null)
        val session = onMain { SessionViewModel(app) }
        val list = onMain { TicketListViewModel() }
        try {
            LocalApi(Response(200, LOGIN), UNAUTHORIZED).use { api ->
                onMain { session.login(api.url, "test@local.test", "password") }
                await { session.session != null && !session.isLoading }
                onMain {
                    assertFalse(session.expireSession("old-token"))
                    assertEquals(TOKEN, session.session?.token)
                    list.load(api.url, TOKEN) { token ->
                        if (session.expireSession(token)) list.clear()
                    }
                }
                await { session.session == null }
                onMain {
                    assertEquals("Tu sesión ha vencido. Inicia sesión nuevamente.", session.error)
                    assertEquals(TicketListState.Loading, list.state)
                }
            }
        } finally {
            onMain { list.clear() }
            preferences.edit().putString("server_url", previousUrl).commit()
        }
    }

    @Test
    fun forbiddenListKeepsSession() {
        val list = onMain { TicketListViewModel() }
        var expired = false
        LocalApi(Response(403, """{"error":"Sin permiso"}""")).use { api ->
            onMain { list.load(api.url, TOKEN) { expired = true } }
            await { list.state is TicketListState.Error || expired }
            onMain {
                assertFalse(expired)
                assertEquals("Sin permiso", (list.state as TicketListState.Error).message)
                list.clear()
            }
        }
    }

    @Test
    fun authenticatedCreation401ClearsForm() {
        val form = onMain { TicketFormViewModel() }
        var expiredToken: String? = null
        LocalApi(UNAUTHORIZED).use { api ->
            onMain {
                form.open()
                form.updateDraft(TicketDraft("Equipo", "Sin red", "Redes", "Aula", "Alta"))
                form.submit(api.url, TOKEN) { token ->
                    expiredToken = token
                    form.clear()
                }
            }
            await { expiredToken != null }
            onMain {
                assertEquals(TOKEN, expiredToken)
                assertFalse(form.isOpen)
                assertFalse(form.isSubmitting)
                assertEquals(TicketDraft(), form.draft)
            }
        }
    }

    @Test
    fun authenticatedDetail401ClearsSelectedTicket() {
        val detail = onMain { TicketDetailViewModel() }
        var expiredToken: String? = null
        LocalApi(UNAUTHORIZED).use { api ->
            onMain {
                detail.open(1, api.url, TOKEN) { token ->
                    expiredToken = token
                    detail.clear()
                }
            }
            await { expiredToken != null }
            onMain {
                assertEquals(TOKEN, expiredToken)
                assertNull(detail.selectedId)
                assertEquals(TicketDetailState.Loading, detail.state)
            }
        }
    }

    @Test
    fun authenticatedUpdate401ClearsDetailWithoutResending() {
        checkUpdateExpiry(false)
    }

    @Test
    fun historyRefresh401AfterConfirmedUpdateClearsDetail() {
        checkUpdateExpiry(true)
    }

    private fun checkUpdateExpiry(afterUpdate: Boolean) {
        val detail = onMain { TicketDetailViewModel() }
        var expiredToken: String? = null
        val responses = if (afterUpdate) {
            arrayOf(Response(200, DETAIL), Response(200, TICKET), UNAUTHORIZED)
        } else {
            arrayOf(Response(200, DETAIL), UNAUTHORIZED)
        }
        LocalApi(*responses).use { api ->
            val expire: (String) -> Unit = { token ->
                expiredToken = token
                detail.clear()
            }
            onMain { detail.open(1, api.url, TOKEN, expire) }
            await { detail.state is TicketDetailState.Content }
            onMain {
                detail.updateDraft(TicketUpdate(note = "Seguimiento"))
                detail.save(User(1, "Admin", "test@local.test", "admin"), api.url, TOKEN, expire)
            }
            await { expiredToken != null }
            onMain {
                assertEquals(TOKEN, expiredToken)
                assertNull(detail.selectedId)
                assertFalse(detail.management.saving)
                assertEquals(TicketUpdate(), detail.management.draft)
                assertEquals(TicketDetailState.Loading, detail.state)
            }
        }
    }

    private fun await(predicate: () -> Boolean) {
        val deadline = SystemClock.elapsedRealtime() + 10_000
        while (SystemClock.elapsedRealtime() < deadline) {
            if (onMain(predicate)) return
            SystemClock.sleep(25)
        }
        assertTrue("La respuesta de la API no llegó a tiempo.", onMain(predicate))
    }

    private fun <T> onMain(action: () -> T): T {
        val result = AtomicReference<Result<T>>()
        instrumentation.runOnMainSync { result.set(runCatching(action)) }
        return result.get().getOrThrow()
    }

    private data class Response(val status: Int, val body: String)

    /** Servidor HTTP local al emulador: no requiere el backend ni dependencias externas. */
    private class LocalApi(vararg responses: Response) : Closeable {
        private val server = ServerSocket(0, 8, InetAddress.getByName("127.0.0.1"))
        val url = "http://127.0.0.1:${server.localPort}"
        private val worker = thread(isDaemon = true, name = "session-test-http") {
            try {
                responses.forEach { response ->
                    server.accept().use { socket ->
                        socket.soTimeout = 10_000
                        val input = socket.getInputStream()
                        // Consumir encabezados y cuerpo antes de devolver la respuesta.
                        val headers = mutableListOf<String>()
                        fun readLine(): String {
                            val line = StringBuilder()
                            while (true) {
                                val byte = input.read()
                                if (byte == -1 || byte == 10) break
                                if (byte != 13) line.append(byte.toChar())
                            }
                            return line.toString()
                        }
                        while (true) {
                            val line = readLine()
                            if (line.isEmpty()) break
                            headers.add(line)
                        }
                        val length = headers.firstOrNull {
                            it.startsWith("Content-Length:", ignoreCase = true)
                        }?.substringAfter(':')?.trim()?.toIntOrNull() ?: 0
                        repeat(length) { input.read() }
                        val reason = when (response.status) {
                            401 -> "Unauthorized"
                            403 -> "Forbidden"
                            else -> "OK"
                        }
                        val bytes = response.body.toByteArray(Charsets.UTF_8)
                        val output = socket.getOutputStream()
                        output.write(
                            ("HTTP/1.1 ${response.status} $reason\r\n" +
                                "Content-Type: application/json\r\n" +
                                "Content-Length: ${bytes.size}\r\n" +
                                "Connection: close\r\n\r\n").toByteArray(Charsets.US_ASCII),
                        )
                        output.write(bytes)
                        output.flush()
                    }
                }
            } catch (exception: java.net.SocketException) {
                if (!server.isClosed) throw exception
            }
        }

        override fun close() {
            server.close()
            worker.join(1_000)
        }
    }

    private companion object {
        const val TOKEN = "session-test-token"
        const val LOGIN = """{"token":"session-test-token","user":{"id":1,"name":"Admin","email":"test@local.test","role":"admin"}}"""
        const val TICKET = """{"id":1,"title":"Equipo","description":"Sin red","category":"Redes","location":"Aula","priority":"Alta","status":"Abierta","requester_id":3,"technician_id":null,"requester_name":"Docente","technician_name":null,"created_at":"2026-12-30","updated_at":"2026-12-30"}"""
        const val DETAIL = """{"ticket":$TICKET,"history":[]}"""
        val UNAUTHORIZED = Response(401, """{"error":"Sesión inválida"}""")
    }
}
