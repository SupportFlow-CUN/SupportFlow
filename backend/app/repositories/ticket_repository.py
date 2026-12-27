import sqlite3

from app.schemas.tickets import HistoryResponse, TicketCreate, TicketResponse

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
