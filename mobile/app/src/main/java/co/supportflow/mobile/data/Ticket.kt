package co.supportflow.mobile.data

/** Datos devueltos por la API de solicitudes (listado y detalle). */
data class Ticket(
    val id: Long,
    val title: String,
    val description: String,
    val category: String,
    val location: String,
    val priority: String,
    val status: String,
    val requesterId: Long,
    val technicianId: Long?,
    val requesterName: String,
    val technicianName: String?,
    val createdAt: String,
    val updatedAt: String,
) {
    val code: String
        get() = "TD-" + id.toString().padStart(4, '0')
}

data class TicketHistoryEntry(
    val id: Long,
    val ticketId: Long,
    val actorId: Long,
    val actorName: String,
    val event: String,
    val createdAt: String,
)

data class TicketDetail(
    val ticket: Ticket,
    val history: List<TicketHistoryEntry>,
)
