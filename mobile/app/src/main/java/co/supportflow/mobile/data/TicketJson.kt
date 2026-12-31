package co.supportflow.mobile.data

import org.json.JSONArray
import org.json.JSONObject

/** Traduce las respuestas JSON de la API a los modelos del móvil. */
object TicketJson {
    fun list(response: String): List<Ticket> {
        val array = JSONArray(response)
        return List(array.length()) { index -> ticket(array.getJSONObject(index)) }
    }

    fun single(response: String): Ticket = ticket(JSONObject(response))

    /** Solo envía los campos que se desea modificar; no altera prioridad ni asignación. */
    fun updateBody(update: TicketUpdate): JSONObject = JSONObject().apply {
        update.status?.let { put("status", it) }
        if (update.note.isNotEmpty()) put("note", update.note)
    }

    fun detail(response: String): TicketDetail {
        val json = JSONObject(response)
        val history = json.getJSONArray("history")
        return TicketDetail(
            ticket = ticket(json.getJSONObject("ticket")),
            history = List(history.length()) { index ->
                val event = history.getJSONObject(index)
                TicketHistoryEntry(
                    id = event.getLong("id"),
                    ticketId = event.getLong("ticket_id"),
                    actorId = event.getLong("actor_id"),
                    actorName = event.getString("actor_name"),
                    event = event.getString("event"),
                    createdAt = event.getString("created_at"),
                )
            },
        )
    }

    private fun ticket(json: JSONObject): Ticket = Ticket(
        id = json.getLong("id"),
        title = json.getString("title"),
        description = json.getString("description"),
        category = json.getString("category"),
        location = json.getString("location"),
        priority = json.getString("priority"),
        status = json.getString("status"),
        requesterId = json.getLong("requester_id"),
        technicianId = if (json.isNull("technician_id")) null else json.getLong("technician_id"),
        requesterName = json.getString("requester_name"),
        technicianName = if (json.isNull("technician_name")) null else json.getString("technician_name"),
        createdAt = json.getString("created_at"),
        updatedAt = json.getString("updated_at"),
    )
}
