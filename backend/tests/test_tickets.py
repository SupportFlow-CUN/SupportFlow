from contextlib import closing
from sqlite3 import IntegrityError

from app.core.database import connect
from app.repositories.ticket_repository import TicketRepository
from app.schemas.tickets import TicketCreate

VALID_TICKET = {
    "title": "  Prueba de conexión  ",
    "description": "Sin internet",
    "location": "Aula 101",
    "category": "Redes",
    "priority": "Alta",
}
TICKET_FIELDS = {
    "id", "title", "description", "location", "category", "priority", "status",
    "requester_id", "technician_id", "requester_name", "technician_name",
    "created_at", "updated_at",
}


def test_ticket_routes_require_session(client):
    for response in (
        client.get("/api/tickets"),
        client.post("/api/tickets", json=VALID_TICKET),
        client.get("/api/tickets/1"),
    ):
        assert response.status_code == 401
        assert response.json() == {"error": "Inicia sesión para continuar."}


def test_create_list_detail_and_history(client, login):
    requester = login("docente@techdesk.test", "DemoDoc123")
    response = client.post("/api/tickets", json=VALID_TICKET, headers=requester)
    assert response.status_code == 201
    ticket = response.json()
    assert set(ticket) == TICKET_FIELDS
    assert ticket["title"] == "Prueba de conexión"
    assert ticket["status"] == "Abierta"
    assert ticket["priority"] == "Alta"
    assert ticket["requester_id"] == 3
    assert ticket["requester_name"] == "Docente de prueba"
    assert ticket["technician_id"] is None
    assert ticket["technician_name"] is None
    assert client.get("/api/tickets", headers=requester).json() == [ticket]
    detail = client.get(f"/api/tickets/{ticket['id']}", headers=requester)
    assert detail.status_code == 200
    assert detail.json()["ticket"] == ticket
    history = detail.json()["history"]
    assert len(history) == 1
    assert set(history[0]) == {"id", "ticket_id", "actor_id", "actor_name", "event", "created_at"}
    assert history[0]["ticket_id"] == ticket["id"]
    assert history[0]["actor_id"] == 3
    assert history[0]["actor_name"] == "Docente de prueba"
    assert history[0]["event"] == "Solicitud registrada"


def test_role_visibility_and_order(client, login):
    requester = login("docente@techdesk.test", "DemoDoc123")
    admin = login("admin@techdesk.test", "DemoAdmin123")
    tech = login("tecnico@techdesk.test", "DemoTec123")
    own = client.post("/api/tickets", headers=requester, json=VALID_TICKET).json()
    internal = client.post(
        "/api/tickets", headers=admin, json={**VALID_TICKET, "requester_id": 3}
    ).json()
    technical = client.post("/api/tickets", headers=tech, json=VALID_TICKET).json()
    assert internal["requester_id"] == 1
    assert technical["requester_id"] == 2
    assert client.get("/api/tickets", headers=requester).json() == [own]
    for headers in (admin, tech):
        assert client.get("/api/tickets", headers=headers).json() == [
            technical, internal, own
        ]
        assert client.get(f"/api/tickets/{own['id']}", headers=headers).status_code == 200
    hidden = client.get(f"/api/tickets/{internal['id']}", headers=requester)
    assert hidden.status_code == 404
    assert hidden.json() == {"error": "Solicitud no encontrada."}


def test_missing_ticket(client, login):
    admin = login("admin@techdesk.test", "DemoAdmin123")
    for ticket_id in (999999, 2**63):
        response = client.get(f"/api/tickets/{ticket_id}", headers=admin)
        assert response.status_code == 404
        assert response.json() == {"error": "Solicitud no encontrada."}
    invalid = client.get("/api/tickets/abc", headers=admin)
    assert invalid.status_code == 404
    assert invalid.json() == {"error": "Ruta no encontrada."}


def test_ticket_validation_messages(client, login):
    requester = login("docente@techdesk.test", "DemoDoc123")
    cases = [
        ("title", "  ", "Título es obligatorio (máximo 120 caracteres)."),
        ("title", "a" * 121, "Título es obligatorio (máximo 120 caracteres)."),
        ("title", "😀" * 61, "Título es obligatorio (máximo 120 caracteres)."),
        ("description", 1, "Descripción es obligatorio (máximo 1000 caracteres)."),
        ("description", "a" * 1001, "Descripción es obligatorio (máximo 1000 caracteres)."),
        ("category", "Inválida", "Categoría no válido."),
        ("category", [], "Categoría no válido."),
        ("location", "", "Ubicación es obligatorio (máximo 100 caracteres)."),
        ("location", "a" * 101, "Ubicación es obligatorio (máximo 100 caracteres)."),
        ("priority", "Urgente", "Prioridad no válido."),
    ]
    for field, value, expected in cases:
        response = client.post(
            "/api/tickets", headers=requester, json={**VALID_TICKET, field: value}
        )
        assert response.status_code == 400
        assert response.json() == {"error": expected}
    missing = client.post("/api/tickets", headers=requester, json={})
    assert missing.status_code == 400
    assert missing.json() == {"error": "Título es obligatorio (máximo 120 caracteres)."}
    assert client.get("/api/tickets", headers=requester).json() == []


def test_invalid_json_and_body_limit(client, login):
    headers = login("docente@techdesk.test", "DemoDoc123")
    headers["Content-Type"] = "application/json"
    for content in ("[", "[]", "null", '{"title":NaN}'):
        response = client.post("/api/tickets", headers=headers, content=content)
        assert response.status_code == 400
        assert response.json() == {"error": "JSON no válido."}
    big = client.post("/api/tickets", headers=headers, content=" " * 20001)
    assert big.status_code == 413
    assert big.json() == {"error": "Solicitud demasiado grande."}


def test_creation_is_persisted(client, login):
    admin = login("admin@techdesk.test", "DemoAdmin123")
    ticket = client.post("/api/tickets", headers=admin, json=VALID_TICKET).json()
    with closing(connect()) as connection:
        row = connection.execute(
            "SELECT title FROM tickets WHERE id = ?", (ticket["id"],)
        ).fetchone()
        assert row["title"] == ticket["title"]
        event = connection.execute(
            "SELECT event FROM ticket_history WHERE ticket_id = ?", (ticket["id"],)
        ).fetchone()
        assert event["event"] == "Solicitud registrada"



def test_creation_rolls_back_if_history_fails(client):
    with closing(connect()) as connection:
        connection.execute(
            """
            CREATE TRIGGER fail_history BEFORE INSERT ON ticket_history
            BEGIN SELECT RAISE(ABORT, 'Prueba de rollback'); END
            """
        )
        try:
            TicketRepository(connection).create(TicketCreate.model_validate(VALID_TICKET), 3)
        except IntegrityError:
            pass
        else:
            raise AssertionError("Se esperaba un error al guardar el historial.")
        assert connection.execute("SELECT COUNT(*) FROM tickets").fetchone()[0] == 0
        assert connection.execute("SELECT COUNT(*) FROM ticket_history").fetchone()[0] == 0


def test_ticket_routes_in_openapi(client):
    paths = client.get("/openapi.json").json()["paths"]
    assert "get" in paths["/api/tickets"]
    assert "post" in paths["/api/tickets"]
    assert "get" in paths["/api/tickets/{ticket_id}"]
    assert "201" in paths["/api/tickets"]["post"]["responses"]
