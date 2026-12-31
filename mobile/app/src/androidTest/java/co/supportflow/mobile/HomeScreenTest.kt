package co.supportflow.mobile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import co.supportflow.mobile.data.Ticket
import co.supportflow.mobile.data.User
import co.supportflow.mobile.ui.HomeScreen
import co.supportflow.mobile.ui.TicketListState
import co.supportflow.mobile.ui.theme.SupportFlowTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val user = User(3, "Docente de prueba", "docente@techdesk.test", "requester")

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
        requesterName = user.name,
        technicianName = null,
        createdAt = "2026-12-30 10:00:00",
        updatedAt = "2026-12-30 10:00:00",
    )

    private fun show(
        state: TicketListState,
        onOpenTicket: (Long) -> Unit = {},
        onRefresh: () -> Unit = {},
    ) {
        compose.setContent {
            SupportFlowTheme {
                HomeScreen(
                    user = user,
                    state = state,
                    onRefresh = onRefresh,
                    onLogout = {},
                    onCreateTicket = {},
                    onOpenTicket = onOpenTicket,
                )
            }
        }
    }

    @Test
    fun displaysLoadingState() {
        show(TicketListState.Loading)
        compose.onNodeWithText("Cargando solicitudes...").assertIsDisplayed()
    }

    @Test
    fun displaysEmptyState() {
        show(TicketListState.Content(emptyList()))
        compose.onNodeWithText("No hay solicitudes registradas.").assertIsDisplayed()
    }

    @Test
    fun displaysErrorAndAllowsRetry() {
        var requests = 0
        show(TicketListState.Error("Sin conexión")) { requests++ }
        compose.onNodeWithText("Sin conexión").assertIsDisplayed()
        compose.onNodeWithText("Reintentar").performClick()
        compose.runOnIdle { assertEquals(1, requests) }
    }

    @Test
    fun opensTheSelectedTicket() {
        var selectedId: Long? = null
        show(TicketListState.Content(listOf(ticket)), onOpenTicket = { selectedId = it })
        compose.onNodeWithText("Equipo sin conexión").performClick()
        compose.runOnIdle { assertEquals(12L, selectedId) }
    }

    @Test
    fun displaysTicketAndAllowsRefresh() {
        var requests = 0
        show(TicketListState.Content(listOf(ticket))) { requests++ }
        compose.onNodeWithText("TD-0012").assertIsDisplayed()
        compose.onNodeWithText("Equipo sin conexión").assertIsDisplayed()
        compose.onNodeWithText("Abierta").assertIsDisplayed()
        compose.onNodeWithText("Técnico: Sin asignar").assertExists()
        compose.onNodeWithText("Actualizar").performClick()
        compose.runOnIdle { assertEquals(1, requests) }
    }
}
