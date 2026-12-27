from typing import Any, get_args

from app.core.errors import AppError
from app.repositories.ticket_repository import TicketRepository
from app.schemas.auth import UserResponse
from app.schemas.tickets import (
    Category,
    Priority,
    TicketCreate,
    TicketDetailResponse,
    TicketResponse,
)

# Equivalente al trim de JavaScript, incluidos los espacios Unicode que admite.
JS_WHITESPACE = (
    "\t\n\v\f\r \u00a0\u1680\u2000\u2001\u2002\u2003\u2004\u2005"
    "\u2006\u2007\u2008\u2009\u200a\u2028\u2029\u202f\u205f\u3000\ufeff"
)


def utf16_length(value: str) -> int:
    return len(value.encode("utf-16-le", errors="surrogatepass")) // 2


def _text(value: Any, label: str, maximum: int) -> str:
    cleaned = value.strip(JS_WHITESPACE) if isinstance(value, str) else ""
    if not cleaned or utf16_length(cleaned) > maximum:
        raise AppError(400, f"{label} es obligatorio (máximo {maximum} caracteres).")
    return cleaned


def _choice(value: Any, choices: tuple, label: str) -> str:
    if not isinstance(value, str) or value not in choices:
        raise AppError(400, f"{label} no válido.")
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
