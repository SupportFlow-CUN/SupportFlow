package co.supportflow.mobile.data

/** Reglas de presentación equivalentes a las del backend. La API decide el permiso final. */
object TicketManagement {
    fun allowedTransitions(status: String): List<String> = when (status) {
        "Abierta" -> listOf("En proceso", "Cerrada")
        "En proceso" -> listOf("Abierta", "Resuelta")
        "Resuelta" -> listOf("En proceso", "Cerrada")
        else -> emptyList()
    }

    fun canManage(user: User, ticket: Ticket): Boolean {
        if (ticket.status == "Cerrada") return false
        return when (user.role) {
            "admin" -> true
            "technician" -> ticket.technicianId == null || ticket.technicianId == user.id.toLong()
            else -> false
        }
    }
}

/** Cambio parcial: estado opcional y nota opcional, sin modificar otros campos del ticket. */
data class TicketUpdate(
    val status: String? = null,
    val note: String = "",
) {
    fun normalized(currentStatus: String): TicketUpdate = copy(
        status = status?.takeUnless { it == currentStatus },
        note = note.trim(),
    )

    fun validationError(currentStatus: String): String? {
        val update = normalized(currentStatus)
        return when {
            currentStatus == "Cerrada" ->
                "No se permite modificar una solicitud cerrada."
            update.status != null && update.status !in TicketManagement.allowedTransitions(currentStatus) ->
                "No se permite ese cambio de estado."
            update.note.length > MAX_NOTE_LENGTH ->
                "La nota no puede superar los $MAX_NOTE_LENGTH caracteres."
            update.status == null && update.note.isEmpty() ->
                "Selecciona un nuevo estado o escribe una nota."
            else -> null
        }
    }

    companion object {
        const val MAX_NOTE_LENGTH = 500
    }
}
