package co.supportflow.mobile

import co.supportflow.mobile.data.Ticket
import co.supportflow.mobile.data.TicketManagement
import co.supportflow.mobile.data.TicketUpdate
import co.supportflow.mobile.data.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TicketUpdateTest {
    private val ticket = Ticket(
        id = 1, title = "Equipo", description = "Falla", category = "Hardware",
        location = "Aula 203", priority = "Alta", status = "Abierta", requesterId = 3,
        technicianId = null, requesterName = "Docente", technicianName = null,
        createdAt = "2026-12-30", updatedAt = "2026-12-30",
    )

    @Test
    fun allowedTransitionsMatchBackend() {
        assertEquals(listOf("En proceso", "Cerrada"), TicketManagement.allowedTransitions("Abierta"))
        assertEquals(listOf("Abierta", "Resuelta"), TicketManagement.allowedTransitions("En proceso"))
        assertEquals(listOf("En proceso", "Cerrada"), TicketManagement.allowedTransitions("Resuelta"))
        assertTrue(TicketManagement.allowedTransitions("Cerrada").isEmpty())
        assertTrue(TicketManagement.allowedTransitions("Desconocido").isEmpty())
    }

    @Test
    fun noChangesAreRejected() {
        assertNotNull(TicketUpdate().validationError("Abierta"))
        assertNotNull(TicketUpdate(status = "Abierta", note = "  ").validationError("Abierta"))
    }

    @Test
    fun validStatusOnlyIsAccepted() {
        assertNull(TicketUpdate(status = "En proceso").validationError("Abierta"))
    }

    @Test
    fun invalidTransitionIsRejected() {
        assertNotNull(TicketUpdate(status = "Resuelta").validationError("Abierta"))
        assertNotNull(TicketUpdate(status = "Abierta").validationError("Cerrada"))
    }

    @Test
    fun noteOnlyIsAcceptedAndTrimmed() {
        val update = TicketUpdate(status = "Abierta", note = "  Diagnóstico realizado  ")
        assertEquals(TicketUpdate(note = "Diagnóstico realizado"), update.normalized("Abierta"))
        assertNull(update.validationError("Abierta"))
    }

    @Test
    fun noteLengthMatchesBackendLimit() {
        assertNull(TicketUpdate(note = "a".repeat(500)).validationError("Abierta"))
        assertNotNull(TicketUpdate(note = "a".repeat(501)).validationError("Abierta"))
    }

    @Test
    fun closedTicketRejectsNotesAndStatusChangesForAllRoles() {
        val closed = ticket.copy(status = "Cerrada")
        val admin = User(1, "Admin", "", "admin")
        val technician = User(2, "Técnico", "", "technician")
        val requester = User(3, "Docente", "", "requester")

        assertFalse(TicketManagement.canManage(admin, closed))
        assertFalse(TicketManagement.canManage(technician, closed))
        assertFalse(TicketManagement.canManage(technician, closed.copy(technicianId = 2)))
        assertFalse(TicketManagement.canManage(requester, closed))
        assertEquals(
            "No se permite modificar una solicitud cerrada.",
            TicketUpdate(note = "Seguimiento").validationError("Cerrada"),
        )
        assertNotNull(TicketUpdate(status = "En proceso").validationError("Cerrada"))
        assertNotNull(TicketUpdate(status = "En proceso", note = "Seguimiento").validationError("Cerrada"))
        assertNotNull(TicketUpdate(status = "Cerrada", note = "Seguimiento").validationError("Cerrada"))
        assertNull(TicketUpdate(status = "Cerrada").validationError("Abierta"))
    }

    @Test
    fun requesterIsReadOnlyAndAdminCanManage() {
        assertFalse(TicketManagement.canManage(User(3, "Docente", "", "requester"), ticket))
        assertTrue(TicketManagement.canManage(User(1, "Admin", "", "admin"), ticket.copy(technicianId = 2)))
    }

    @Test
    fun technicianCanManageUnassignedAndOwnTicketsOnly() {
        val technician = User(2, "Técnico", "", "technician")
        assertTrue(TicketManagement.canManage(technician, ticket))
        assertTrue(TicketManagement.canManage(technician, ticket.copy(technicianId = 2)))
        assertFalse(TicketManagement.canManage(technician, ticket.copy(technicianId = 4)))
    }
}
