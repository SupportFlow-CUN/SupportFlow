package co.supportflow.mobile.data

data class TicketDraft(
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val location: String = "",
    val priority: String = "",
) {
    fun normalized() = copy(
        title = title.trim(),
        description = description.trim(),
        location = location.trim(),
    )

    fun validationErrors(): Map<String, String> {
        val draft = normalized()

        return buildMap {
            if (draft.title.isBlank() || draft.title.length > 120) {
                put("title", "Título obligatorio (máximo 120 caracteres).")
            }

            if (draft.description.isBlank() || draft.description.length > 1000) {
                put("description", "Descripción obligatoria (máximo 1000 caracteres).")
            }

            if (draft.category !in CATEGORIES) {
                put("category", "Selecciona una categoría válida.")
            }

            if (draft.location.isBlank() || draft.location.length > 100) {
                put("location", "Ubicación obligatoria (máximo 100 caracteres).")
            }

            if (draft.priority !in PRIORITIES) {
                put("priority", "Selecciona una prioridad válida.")
            }
        }
    }

    companion object {
        val CATEGORIES = listOf(
            "Hardware",
            "Software",
            "Redes",
            "Cuentas y accesos",
            "Otros",
        )

        val PRIORITIES = listOf(
            "Baja",
            "Media",
            "Alta",
            "Crítica",
        )
    }
}