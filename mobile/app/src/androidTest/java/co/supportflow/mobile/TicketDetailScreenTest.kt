package co.supportflow.mobile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import co.supportflow.mobile.data.Ticket
import co.supportflow.mobile.data.TicketDetail
import co.supportflow.mobile.data.TicketHistoryEntry
import co.supportflow.mobile.ui.TicketDetailScreen
import co.supportflow.mobile.ui.TicketDetailState
import co.supportflow.mobile.ui.theme.SupportFlowTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TicketDetailScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val ticket = Ticket(
        id = 12,
        title = "Equipo sin conexión",
        description = "No tiene red",
        category = "Redes",
        location = "Aula 203",
        priority = "Alta",
        status = "Abierta",
        requesterId = 3,
        technicianId = null,
        requesterName = "Docente de prueba",
        technicianName = null,
        createdAt = "2026-12-30 10:00:00",
        updatedAt = "2026-12-30 10:00:00",
    )
    private val entry = TicketHistoryEntry(
        id = 1,
        ticketId = 12,
        actorId = 3,
        actorName = "Docente de prueba",
        event = "Solicitud registrada",
        createdAt = "2026-12-30 10:00:00",
    )

    private fun show(
        state: TicketDetailState,
        onBack: () -> Unit = {},
        onRefresh: () -> Unit = {},
    ) {
        compose.setContent {
            SupportFlowTheme {
                TicketDetailScreen(state, onBack = onBack, onRefresh = onRefresh)
            }
        }
    }

    @Test
    fun displaysLoading() {
        show(TicketDetailState.Loading)
        compose.onNodeWithText("Cargando detalle...").assertIsDisplayed()
    }

    @Test
    fun displaysErrorAndAllowsRetry() {
        var requests = 0
        show(TicketDetailState.Error("Sin conexión"), onRefresh = { requests++ })
        compose.onNodeWithText("Sin conexión").assertIsDisplayed()
        compose.onNodeWithText("Reintentar").performClick()
        compose.runOnIdle { assertEquals(1, requests) }
    }

    @Test
    fun displaysTicketAndHistory() {
        show(TicketDetailState.Content(TicketDetail(ticket, listOf(entry))))
        compose.onNodeWithText("TD-0012").assertIsDisplayed()
        compose.onNodeWithText("Equipo sin conexión").assertIsDisplayed()
        compose.onNodeWithTag("ticket_detail_content")
            .performScrollToNode(hasText("Solicitud registrada"))
        compose.onNodeWithText("Solicitud registrada").assertIsDisplayed()
    }

    @Test
    fun displaysEmptyHistoryAndAllowsBack() {
        var back = 0
        show(TicketDetailState.Content(TicketDetail(ticket, emptyList())), onBack = { back++ })
        compose.onNodeWithTag("ticket_detail_content")
            .performScrollToNode(hasText("No hay actividad registrada."))
        compose.onNodeWithText("No hay actividad registrada.").assertIsDisplayed()
        compose.onNodeWithText("Volver").performClick()
        compose.runOnIdle { assertEquals(1, back) }
    }
}
