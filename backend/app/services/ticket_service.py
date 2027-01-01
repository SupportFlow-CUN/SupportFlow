from typing import Any, get_args

from app.core.errors import AppError
from app.repositories.ticket_repository import TicketRepository
from app.schemas.auth import UserResponse
from app.schemas.tickets import (
    Category,
    Priority,
    Status,
    TechnicianResponse,
    TicketCreate,
    TicketDetailResponse,
    TicketResponse,
)

# Equivalente al trim de JavaScript, incluidos los espacios Unicode que admite.
JS_WHITESPACE = (
    "\t\n\v\f\r \u00a0\u1680\u2000\u2001\u2002\u2003\u2004\u2005"
    "\u2006\u2007\u2008\u2009\u200a\u2028\u2029\u202f\u205f\u3000\ufeff"
)

FEMININE_LABELS = {"Descripción", "Categoría", "Ubicación", "Prioridad", "Nota"}

TRANSITIONS = {
    "Abierta": ("En proceso", "Cerrada"),
    "En proceso": ("Abierta", "Resuelta"),
    "Resuelta": ("En proceso", "Cerrada"),
    "Cerrada": (),
}


def _check_technician_permission(
    user: UserResponse, ticket: TicketResponse, technician_id: int | None
) -> None:
    if user.role == "technician" and (
        ticket.technician_id not in (None, user.id)
        or technician_id not in (ticket.technician_id, user.id)
    ):
        raise AppError(403, "Solo puedes gestionar solicitudes sin asignación o asignadas a ti.")


def _update_events(
    ticket: TicketResponse,
    status: str,
    priority: str,
    technician: TechnicianResponse | None,
    data: dict[str, Any],
) -> list[str]:
    events = []
    if status != ticket.status:
        events.append(f"Estado: {ticket.status} → {status}")
    if priority != ticket.priority:
        events.append(f"Prioridad: {ticket.priority} → {priority}")
    technician_id = technician.id if technician else None
    if technician_id != ticket.technician_id:
        events.append(f"Asignación: {technician.name if technician else 'Sin asignar'}")
    note = data.get("note", "")
    # Una nota vacía o con solo espacios se ignora; cualquier otro valor se valida.
    if not isinstance(note, str) or note.strip(JS_WHITESPACE):
        events.append(f"Nota: {_text(note, 'Nota', 500)}")
    return events


def utf16_length(value: str) -> int:
    return len(value.encode("utf-16-le", errors="surrogatepass")) // 2


def _agree(label: str, adjective: str) -> str:
    """Concuerda el adjetivo con el género del campo: "Categoría no válida"."""
    return adjective[:-1] + "a" if label in FEMININE_LABELS else adjective


def _text(value: Any, label: str, maximum: int) -> str:
    cleaned = value.strip(JS_WHITESPACE) if isinstance(value, str) else ""
    if not cleaned or utf16_length(cleaned) > maximum:
        required = _agree(label, "obligatorio")
        raise AppError(400, f"{label} es {required} (máximo {maximum} caracteres).")
    return cleaned


def _choice(value: Any, choices: tuple, label: str) -> str:
    if not isinstance(value, str) or value not in choices:
        raise AppError(400, f"{label} no {_agree(label, 'válido')}.")
    return value


class TicketService:
    def __init__(self, tickets: TicketRepository):
        self._tickets = tickets

    def list_tickets(self, user: UserResponse) -> list[TicketResponse]:
        requester_id = user.id if user.role == "requester" else None
        return self._tickets.list_tickets(requester_id)

    def ticket_for(self, user: UserResponse, ticket_id: int) -> TicketResponse:
        # Evita desbordar SQLite con identificadores fuera de su rango entero.
        ticket = self._tickets.find(ticket_id) if ticket_id <= 2**63 - 1 else None
        if ticket is None or (user.role == "requester" and ticket.requester_id != user.id):
            raise AppError(404, "Solicitud no encontrada.")
        return ticket

    def detail(self, user: UserResponse, ticket_id: int) -> TicketDetailResponse:
        ticket = self.ticket_for(user, ticket_id)
        return TicketDetailResponse(ticket=ticket, history=self._tickets.history(ticket_id))

    def create(self, user: UserResponse, data: dict[str, Any]) -> TicketResponse:
        # Se conserva el orden de validación y los mensajes del servidor original.
        validated = TicketCreate(
            title=_text(data.get("title"), "Título", 120),
            description=_text(data.get("description"), "Descripción", 1000),
            category=_choice(data.get("category"), get_args(Category), "Categoría"),
            location=_text(data.get("location"), "Ubicación", 100),
            priority=_choice(data.get("priority"), get_args(Priority), "Prioridad"),
        )
        # La identidad proviene de la sesión, nunca del cuerpo enviado por el cliente.
        return self._tickets.create(validated, user.id)


    def list_technicians(self, user: UserResponse) -> list[TechnicianResponse]:
        if user.role == "requester":
            raise AppError(403, "No autorizado.")
        return self._tickets.list_technicians()

    def _validate_technician(self, value: Any) -> TechnicianResponse | None:
        if value is None:
            return None
        # Number.isInteger de JavaScript admite 2.0, pero no true ni "2".
        if (
            type(value) not in (int, float)
            or (isinstance(value, float) and not value.is_integer())
            or not -(2**63) <= value <= 2**63 - 1
        ):
            raise AppError(400, "Técnico no válido.")
        technician = self._tickets.find_technician(int(value))
        if technician is None:
            raise AppError(400, "Técnico no válido.")
        return technician

    def update(
        self, user: UserResponse, ticket_id: int, data: dict[str, Any]
    ) -> TicketResponse:
        if user.role == "requester":
            raise AppError(403, "No tienes permiso para modificar la gestión.")
        with self._tickets.update_transaction():
            ticket = self.ticket_for(user, ticket_id)
            status = _choice(data.get("status", ticket.status), get_args(Status), "Estado")
            priority = _choice(
                data.get("priority", ticket.priority), get_args(Priority), "Prioridad"
            )
            if status != ticket.status and status not in TRANSITIONS[ticket.status]:
                raise AppError(400, "No se permite ese cambio de estado.")
            technician = self._validate_technician(data.get("technician_id", ticket.technician_id))
            technician_id = technician.id if technician else None
            _check_technician_permission(user, ticket, technician_id)
            events = _update_events(ticket, status, priority, technician, data)
            if ticket.status == "Cerrada" and events:
                raise AppError(400, "Una solicitud cerrada no se modifica.")
            return self._tickets.update(ticket_id, user.id, status, priority, technician_id, events)
