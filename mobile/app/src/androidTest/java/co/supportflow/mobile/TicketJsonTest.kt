package co.supportflow.mobile

import androidx.test.ext.junit.runners.AndroidJUnit4
import co.supportflow.mobile.data.TicketJson
import org.json.JSONException
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TicketJsonTest {
    private val sample = """
        {
            "id": 12, "title": "Equipo sin conexión", "description": "No tiene red",
            "category": "Redes", "location": "Aula 203", "priority": "Alta",
            "status": "Abierta", "requester_id": 3, "technician_id": null,
            "requester_name": "Docente de prueba", "technician_name": null,
            "created_at": "2026-12-30 10:00:00", "updated_at": "2026-12-30 10:00:00"
        }
    """.trimIndent()

    @Test
    fun parsesListAndNullableTechnician() {
        val ticket = TicketJson.list("[$sample]").single()
        assertEquals(12L, ticket.id)
        assertEquals("TD-0012", ticket.code)
        assertEquals("Equipo sin conexión", ticket.title)
        assertEquals("Alta", ticket.priority)
        assertEquals("Abierta", ticket.status)
        assertEquals("Aula 203", ticket.location)
        assertNull(ticket.technicianId)
        assertNull(ticket.technicianName)
    }

    @Test
    fun parsesAssignedTechnician() {
        val assigned = JSONObject(sample)
            .put("technician_id", 2)
            .put("technician_name", "Técnico de soporte")
        val ticket = TicketJson.list("[$assigned]").single()
        assertEquals(2L, ticket.technicianId)
        assertEquals("Técnico de soporte", ticket.technicianName)
    }

    @Test
    fun parsesEmptyList() {
        assertTrue(TicketJson.list("[]").isEmpty())
    }

    @Test
    fun parsesDetailWithHistory() {
        val detail = TicketJson.detail("""
            {
                "ticket": $sample,
                "history": [
                    {"id": 1, "ticket_id": 12, "actor_id": 3,
                     "actor_name": "Docente de prueba", "event": "Solicitud registrada",
                     "created_at": "2026-12-30 10:00:00"}
                ]
            }
        """.trimIndent())
        assertEquals(12L, detail.ticket.id)
        assertEquals(12L, detail.history.single().ticketId)
        assertEquals("Solicitud registrada", detail.history.single().event)
        assertEquals("Docente de prueba", detail.history.single().actorName)
    }

    @Test(expected = JSONException::class)
    fun rejectsUnexpectedListFormat() {
        TicketJson.list("{}")
    }
}
