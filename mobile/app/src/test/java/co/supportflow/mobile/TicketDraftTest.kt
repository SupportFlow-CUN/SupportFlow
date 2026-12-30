package co.supportflow.mobile

import co.supportflow.mobile.data.TicketDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TicketDraftTest {

    private val validDraft = TicketDraft(
        title = "Computador no enciende",
        description = "El equipo presenta una falla de encendido.",
        category = "Hardware",
        location = "Aula 203",
        priority = "Alta",
    )

    @Test
    fun emptyFieldsAreRejected() {
        val errors = TicketDraft().validationErrors()

        assertEquals(
            setOf("title", "description", "category", "location", "priority"),
            errors.keys,
        )
    }

    @Test
    fun whitespaceOnlyIsRejected() {
        val draft = validDraft.copy(
            title = "   ",
            description = "   ",
            location = "   ",
        )

        assertEquals(
            setOf("title", "description", "location"),
            draft.validationErrors().keys,
        )
    }

    @Test
    fun validTicketIsAccepted() {
        assertTrue(validDraft.validationErrors().isEmpty())
    }

    @Test
    fun maximumLengthsAreAccepted() {
        val draft = validDraft.copy(
            title = "A".repeat(120),
            description = "B".repeat(1000),
            location = "C".repeat(100),
        )

        assertTrue(draft.validationErrors().isEmpty())
    }

    @Test
    fun excessiveLengthsAreRejected() {
        val draft = validDraft.copy(
            title = "A".repeat(121),
            description = "B".repeat(1001),
            location = "C".repeat(101),
        )

        assertEquals(
            setOf("title", "description", "location"),
            draft.validationErrors().keys,
        )
    }

    @Test
    fun invalidOptionsAreRejected() {
        val draft = validDraft.copy(
            category = "Inválida",
            priority = "Urgente",
        )

        assertEquals(
            setOf("category", "priority"),
            draft.validationErrors().keys,
        )
    }

    @Test
    fun validOptionsAreAccepted() {
        for (category in TicketDraft.CATEGORIES) {
            for (priority in TicketDraft.PRIORITIES) {
                val draft = validDraft.copy(
                    category = category,
                    priority = priority,
                )

                assertTrue(draft.validationErrors().isEmpty())
            }
        }
    }

    @Test
    fun surroundingSpacesAreRemoved() {
        val draft = validDraft.copy(
            title = "  Computador no enciende  ",
            description = "  El equipo presenta una falla de encendido.  ",
            location = "  Aula 203  ",
        )

        assertEquals(validDraft, draft.normalized())
    }
}