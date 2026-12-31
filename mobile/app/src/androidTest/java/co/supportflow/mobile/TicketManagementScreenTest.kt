package co.supportflow.mobile

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import co.supportflow.mobile.data.Ticket
import co.supportflow.mobile.data.TicketDetail
import co.supportflow.mobile.data.TicketUpdate
import co.supportflow.mobile.data.User
import co.supportflow.mobile.ui.TicketDetailScreen
import co.supportflow.mobile.ui.TicketDetailState
import co.supportflow.mobile.ui.TicketManagementForm
import co.supportflow.mobile.ui.TicketManagementState
import co.supportflow.mobile.ui.theme.SupportFlowTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TicketManagementScreenTest {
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

    private fun showDetail(user: User, selected: Ticket = ticket) {
        compose.setContent {
            SupportFlowTheme {
                TicketDetailScreen(
                    state = TicketDetailState.Content(TicketDetail(selected, emptyList())),
                    onBack = {},
                    onRefresh = {},
                    user = user,
                )
            }
        }
    }

    private fun showForm(
        selected: Ticket = ticket,
        initial: TicketManagementState = TicketManagementState(),
        onSave: (TicketUpdate) -> Unit = {},
    ) {
        compose.setContent {
            SupportFlowTheme {
                var state by remember { mutableStateOf(initial) }
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TicketManagementForm(
                        selected,
                        state,
                        onDraftChange = { state = state.copy(draft = it) },
                        onSave = { onSave(state.draft) },
                    )
                }
            }
        }
    }

    @Test
    fun requesterCanOnlyRead() {
        showDetail(User(3, "Docente", "docente@test.local", "requester"))
        compose.onNodeWithText("Consulta de solo lectura.").assertIsDisplayed()
        compose.onNodeWithTag("ticket_management_form").assertDoesNotExist()
    }

    @Test
    fun technicianCannotManageTicketAssignedToAnother() {
        showDetail(
            User(2, "Técnico", "tecnico@test.local", "technician"),
            ticket.copy(technicianId = 8),
        )
        compose.onNodeWithText("Consulta de solo lectura.").assertIsDisplayed()
        compose.onNodeWithTag("ticket_management_form").assertDoesNotExist()
    }

    @Test
    fun technicianCanManageUnassignedTicket() {
        showDetail(User(2, "Técnico", "tecnico@test.local", "technician"))
        compose.onNodeWithText("Gestión de solicitud").assertIsDisplayed()
        compose.onNodeWithTag("ticket_update_status").assertIsDisplayed()
    }

    @Test
    fun choosesAllowedStatusAndSubmits() {
        var submitted: TicketUpdate? = null
        showForm(onSave = { submitted = it })
        compose.onNodeWithTag("ticket_update_save").assertIsNotEnabled()
        compose.onNodeWithTag("ticket_update_status").performClick()
        compose.onNodeWithText("Resuelta").assertDoesNotExist()
        compose.onNodeWithText("En proceso").performClick()
        compose.onNodeWithTag("ticket_update_save").performScrollTo().assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(TicketUpdate(status = "En proceso"), submitted) }
    }

    @Test
    fun closedTicketIsReadOnlyForAdminAndTechnician() {
        val closed = ticket.copy(status = "Cerrada", technicianId = 2)
        val activeUser = mutableStateOf(User(1, "Admin", "admin@test.local", "admin"))
        compose.setContent {
            SupportFlowTheme {
                TicketDetailScreen(
                    state = TicketDetailState.Content(TicketDetail(closed, emptyList())),
                    onBack = {},
                    onRefresh = {},
                    user = activeUser.value,
                    management = TicketManagementState(draft = TicketUpdate(note = "Seguimiento")),
                )
            }
        }

        fun assertReadOnly() {
            compose.onNodeWithText("Consulta de solo lectura.").assertIsDisplayed()
            compose.onNodeWithTag("ticket_management_form").assertDoesNotExist()
            compose.onNodeWithTag("ticket_update_status").assertDoesNotExist()
            compose.onNodeWithTag("ticket_update_note").assertDoesNotExist()
            compose.onNodeWithTag("ticket_update_save").assertDoesNotExist()
        }

        assertReadOnly()
        compose.runOnIdle {
            activeUser.value = User(2, "Técnico", "tecnico@test.local", "technician")
        }
        assertReadOnly()
    }

    @Test
    fun validatesNoteLength() {
        showForm(initial = TicketManagementState(draft = TicketUpdate(note = "a".repeat(501))))
        compose.onNodeWithTag("ticket_update_save").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText("La nota no puede superar los 500 caracteres.").assertIsDisplayed()
    }

    @Test
    fun preventsRepeatedSaveDuringRequest() {
        showForm(
            initial = TicketManagementState(
                draft = TicketUpdate(status = "En proceso"),
                saving = true,
            ),
        )
        val save = compose.onNodeWithTag("ticket_update_save")
        save.performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText("Guardando...").assertIsDisplayed()
        compose.onNodeWithTag("ticket_update_status").assertIsNotEnabled()
    }

    @Test
    fun requiresRefreshAfterUnconfirmedSave() {
        showForm(
            initial = TicketManagementState(
                draft = TicketUpdate(note = "Una nota"),
                needsRefresh = true,
            ),
        )
        compose.onNodeWithTag("ticket_update_save").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithTag("ticket_update_note").assertIsNotEnabled()
    }
}
