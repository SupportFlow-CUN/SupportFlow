import sqlite3
from collections.abc import Iterator
from contextlib import contextmanager

from app.schemas.tickets import HistoryResponse, TechnicianResponse, TicketCreate, TicketResponse

TICKET_SELECT = """
SELECT t.*, r.name AS requester_name, u.name AS technician_name
FROM tickets t
JOIN users r ON r.id = t.requester_id
LEFT JOIN users u ON u.id = t.technician_id
"""


class TicketRepository:
    def __init__(self, connection: sqlite3.Connection):
        self._connection = connection

    def list_tickets(self, requester_id: int | None = None) -> list[TicketResponse]:
        sql = TICKET_SELECT
        params = ()
        if requester_id is not None:
            sql += " WHERE t.requester_id = ?"
            params = (requester_id,)
        rows = self._connection.execute(sql + " ORDER BY t.id DESC", params)
        return [TicketResponse.model_validate(dict(row)) for row in rows]

    def find(self, ticket_id: int) -> TicketResponse | None:
        row = self._connection.execute(
            TICKET_SELECT + " WHERE t.id = ?", (ticket_id,)
        ).fetchone()
        return TicketResponse.model_validate(dict(row)) if row else None

    def history(self, ticket_id: int) -> list[HistoryResponse]:
        rows = self._connection.execute(
            """
            SELECT h.*, u.name AS actor_name
            FROM ticket_history h JOIN users u ON h.actor_id = u.id
            WHERE h.ticket_id = ? ORDER BY h.id DESC
            """,
            (ticket_id,),
        )
        return [HistoryResponse.model_validate(dict(row)) for row in rows]

    def create(self, data: TicketCreate, requester_id: int) -> TicketResponse:
        # La solicitud y su historial se guardan en la misma transacción.
        with self._connection:
            ticket_id = self._connection.execute(
                """
                INSERT INTO tickets(title, description, category, location, priority, requester_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """,
                (data.title, data.description, data.category, data.location,
                 data.priority, requester_id),
            ).lastrowid
            if ticket_id is None:
                raise RuntimeError("No se obtuvo el identificador de la solicitud.")
            self._connection.execute(
                "INSERT INTO ticket_history(ticket_id, actor_id, event) VALUES (?, ?, ?)",
                (ticket_id, requester_id, "Solicitud registrada"),
            )
            ticket = self.find(ticket_id)
            if ticket is None:
                raise RuntimeError("No se pudo consultar la solicitud creada.")
            return ticket


    def list_technicians(self) -> list[TechnicianResponse]:
        rows = self._connection.execute(
            "SELECT id, name FROM users WHERE role = 'technician' ORDER BY name"
        )
        return [TechnicianResponse.model_validate(dict(row)) for row in rows]

    def find_technician(self, technician_id: int) -> TechnicianResponse | None:
        row = self._connection.execute(
            "SELECT id, name FROM users WHERE id = ? AND role = 'technician'",
            (technician_id,),
        ).fetchone()
        return TechnicianResponse.model_validate(dict(row)) if row else None

    @contextmanager
    def update_transaction(self) -> Iterator[None]:
        # Bloquea escrituras concurrentes antes de verificar estado y asignación.
        with self._connection:
            self._connection.execute("BEGIN IMMEDIATE")
            yield

    def update(
        self,
        ticket_id: int,
        actor_id: int,
        status: str,
        priority: str,
        technician_id: int | None,
        events: list[str],
    ) -> TicketResponse:
        # El servicio abre una transacción que incluye validaciones y escritura.
        self._connection.execute(
            """
            UPDATE tickets SET status = ?, priority = ?, technician_id = ?,
                updated_at = datetime('now')
            WHERE id = ?
            """,
            (status, priority, technician_id, ticket_id),
        )
        self._connection.executemany(
            "INSERT INTO ticket_history(ticket_id, actor_id, event) VALUES (?, ?, ?)",
            [(ticket_id, actor_id, event) for event in events],
        )
        ticket = self.find(ticket_id)
        if ticket is None:
            raise RuntimeError("No se pudo consultar la solicitud actualizada.")
        return ticket
