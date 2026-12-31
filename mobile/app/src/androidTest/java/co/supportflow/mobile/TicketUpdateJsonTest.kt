package co.supportflow.mobile

import androidx.test.ext.junit.runners.AndroidJUnit4
import co.supportflow.mobile.data.TicketJson
import co.supportflow.mobile.data.TicketUpdate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TicketUpdateJsonTest {
    @Test
    fun statusOnlyDoesNotSendOtherFields() {
        val json = TicketJson.updateBody(TicketUpdate(status = "En proceso"))
        assertEquals(1, json.length())
        assertEquals("En proceso", json.getString("status"))
        assertFalse(json.has("note"))
    }

    @Test
    fun noteOnlyDoesNotSendStatusOrAssignment() {
        val json = TicketJson.updateBody(TicketUpdate(note = "Revisión técnica"))
        assertEquals(1, json.length())
        assertEquals("Revisión técnica", json.getString("note"))
        assertFalse(json.has("status"))
        assertFalse(json.has("technician_id"))
    }

    @Test
    fun sendsStatusAndNoteTogether() {
        val json = TicketJson.updateBody(TicketUpdate(status = "Resuelta", note = "Equipo reparado"))
        assertEquals(2, json.length())
        assertEquals("Resuelta", json.getString("status"))
        assertEquals("Equipo reparado", json.getString("note"))
        assertFalse(json.has("priority"))
    }

    @Test
    fun parsesUpdatedTicketResponse() {
        val ticket = TicketJson.single("""
            {"id":1,"title":"Equipo","description":"Falla","category":"Hardware",
             "location":"Aula 203","priority":"Alta","status":"Resuelta","requester_id":3,
             "technician_id":2,"requester_name":"Docente","technician_name":"Técnico",
             "created_at":"2026-12-30 10:00:00","updated_at":"2026-12-30 11:00:00"}
        """.trimIndent())
        assertEquals(1L, ticket.id)
        assertEquals("Resuelta", ticket.status)
        assertEquals(2L, ticket.technicianId)
    }
}
