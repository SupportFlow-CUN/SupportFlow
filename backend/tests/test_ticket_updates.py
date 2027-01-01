from contextlib import closing
from sqlite3 import IntegrityError

from app.core.database import connect
from app.core.security import hash_password
from app.repositories.ticket_repository import TicketRepository
from app.schemas.auth import UserResponse
from app.services.ticket_service import TicketService

VALID_TICKET = {
    "title": "Equipo sin conexión",
    "description": "No se puede acceder a internet",
    "category": "Redes",
    "priority": "Media",
    "location": "Aula 101",
}


def _admin(login):
    return login("admin@techdesk.test", "DemoAdmin123")


def _tech(login):
    return login("tecnico@techdesk.test", "DemoTec123")


def _requester(login):
    return login("docente@techdesk.test", "DemoDoc123")


def _create(client, headers):
    response = client.post("/api/tickets", headers=headers, json=VALID_TICKET)
    assert response.status_code == 201
    return f"/api/tickets/{response.json()['id']}"


def _error(response, code, message):
    assert response.status_code == code
    assert response.json() == {"error": message}


def _second_technician():
    with closing(connect()) as connection, connection:
        return connection.execute(
            "INSERT INTO users(name, email, password_hash, role) VALUES (?, ?, ?, ?)",
            ("Ana de soporte", "ana@techdesk.test", hash_password("DemoAna123"), "technician"),
        ).lastrowid


def test_update_routes_require_session(client):
    for response in (
        client.get("/api/technicians"),
        client.patch("/api/tickets/1", json={}),
    ):
        _error(response, 401, "Inicia sesión para continuar.")


def test_technician_list_only_authorized_roles(client, login):
    other_id = _second_technician()
    expected = [
        {"id": other_id, "name": "Ana de soporte"},
        {"id": 2, "name": "Técnico de soporte"},
    ]
    for headers in (_admin(login), _tech(login)):
        response = client.get("/api/technicians", headers=headers)
        assert response.status_code == 200
        assert response.json() == expected
    _error(client.get("/api/technicians", headers=_requester(login)), 403, "No autorizado.")


def test_requester_cannot_update_even_own_ticket(client, login):
    requester = _requester(login)
    path = _create(client, requester)
    before = client.get(path, headers=requester).json()
    for target in (path, "/api/tickets/999"):
        _error(
            client.patch(target, headers=requester, json={"status": "En proceso"}),
            403, "No tienes permiso para modificar la gestión.",
        )
    assert client.get(path, headers=requester).json() == before


def test_admin_update_and_history(client, login):
    admin = _admin(login)
    path = _create(client, _requester(login))
    response = client.patch(
        path, headers=admin,
        json={
            "status": "En proceso", "priority": "Alta",
            "technician_id": 2, "note": "  Revisando el equipo  ",
        },
    )
    assert response.status_code == 200
    ticket = response.json()
    assert ticket["status"] == "En proceso"
    assert ticket["priority"] == "Alta"
    assert ticket["technician_id"] == 2
    assert ticket["technician_name"] == "Técnico de soporte"
    detail = client.get(path, headers=admin).json()
    assert detail["ticket"] == ticket
    assert [h["event"] for h in detail["history"]] == [
        "Nota: Revisando el equipo",
        "Asignación: Técnico de soporte",
        "Prioridad: Media → Alta",
        "Estado: Abierta → En proceso",
        "Solicitud registrada",
    ]
    assert all(h["actor_id"] == 1 for h in detail["history"][:4])
    assert all(h["actor_name"] == "Administración TI" for h in detail["history"][:4])
    assert client.get("/api/tickets", headers=admin).json() == [ticket]


def test_v1_status_transition_matrix(client, login):
    admin = _admin(login)
    path = _create(client, admin)
    transitions = {
        "Abierta": {"En proceso", "Cerrada"},
        "En proceso": {"Abierta", "Resuelta"},
        "Resuelta": {"En proceso", "Cerrada"},
        "Cerrada": set(),
    }
    for current, allowed in transitions.items():
        for target in transitions:
            with closing(connect()) as connection, connection:
                connection.execute("UPDATE tickets SET status = ?", (current,))
            response = client.patch(path, headers=admin, json={"status": target})
            if target == current or target in allowed:
                assert response.status_code == 200
                assert response.json()["status"] == target
            else:
                _error(response, 400, "No se permite ese cambio de estado.")
                assert client.get(path, headers=admin).json()["ticket"]["status"] == current


def test_technician_can_manage_own_or_unassigned_but_not_others(client, login):
    other_id = _second_technician()
    admin = _admin(login)
    tech = _tech(login)
    path = _create(client, _requester(login))
    message = "Solo puedes gestionar solicitudes sin asignación o asignadas a ti."
    # Puede gestionar una solicitud sin asignar, sin tomarla o asignándosela.
    assert client.patch(path, headers=tech, json={"status": "En proceso"}).status_code == 200
    _error(client.patch(path, headers=tech, json={"technician_id": other_id}), 403, message)
    assert client.patch(path, headers=tech, json={"technician_id": 2}).status_code == 200
    assert client.patch(path, headers=tech, json={"status": "Resuelta"}).status_code == 200
    for value in (None, other_id):
        _error(client.patch(path, headers=tech, json={"technician_id": value}), 403, message)
    assert client.patch(path, headers=admin, json={"technician_id": other_id}).status_code == 200
    before = client.get(path, headers=admin).json()
    _error(client.patch(path, headers=tech, json={"note": "Nota ajena"}), 403, message)
    assert client.get(path, headers=admin).json() == before
    # El administrador sí puede retirar la asignación.
    response = client.patch(path, headers=admin, json={"technician_id": None})
    assert response.status_code == 200
    assert response.json()["technician_id"] is None
    assert client.get(path, headers=admin).json()["history"][0]["event"] == (
        "Asignación: Sin asignar"
    )


def test_closed_ticket_rejects_changes_and_notes(client, login):
    admin = _admin(login)
    path = _create(client, admin)
    assert client.patch(path, headers=admin, json={"status": "Cerrada"}).status_code == 200
    before = client.get(path, headers=admin).json()
    for data in ({"priority": "Alta"}, {"technician_id": 2}, {"note": "Confirmado"}):
        _error(
            client.patch(path, headers=admin, json=data),
            400, "Una solicitud cerrada no se modifica.",
        )
    # Una nota vacía o con solo espacios no es un cambio.
    for note in ("", "   "):
        assert client.patch(path, headers=admin, json={"note": note}).status_code == 200
    assert client.get(path, headers=admin).json() == before


def test_blank_note_does_not_block_other_changes(client, login):
    admin = _admin(login)
    path = _create(client, admin)
    data = {"priority": "Alta", "note": "   "}
    assert client.patch(path, headers=admin, json=data).status_code == 200
    detail = client.get(path, headers=admin).json()
    assert detail["ticket"]["priority"] == "Alta"
    assert not any(item["event"].startswith("Nota") for item in detail["history"])


def test_update_validation_errors_leave_ticket_and_history_unchanged(client, login):
    admin = _admin(login)
    path = _create(client, admin)
    before = client.get(path, headers=admin).json()
    cases = [
        ({"status": None}, "Estado no válido."),
        ({"status": "Pendiente"}, "Estado no válido."),
        ({"priority": None}, "Prioridad no válida."),
        ({"priority": "Urgente"}, "Prioridad no válida."),
        ({"technician_id": 1}, "Técnico no válido."),
        ({"technician_id": 3}, "Técnico no válido."),
        ({"technician_id": 999}, "Técnico no válido."),
        ({"technician_id": True}, "Técnico no válido."),
        ({"technician_id": "2"}, "Técnico no válido."),
        ({"technician_id": 2.5}, "Técnico no válido."),
        ({"technician_id": 2**64}, "Técnico no válido."),
        ({"note": None}, "Nota es obligatoria (máximo 500 caracteres)."),
        ({"note": "a" * 501}, "Nota es obligatoria (máximo 500 caracteres)."),
        ({"note": "😀" * 251}, "Nota es obligatoria (máximo 500 caracteres)."),
    ]
    for data, message in cases:
        _error(client.patch(path, headers=admin, json=data), 400, message)
    assert client.get(path, headers=admin).json() == before
    # JavaScript trata 2.0 como entero; el contrato original lo acepta.
    assert client.patch(path, headers=admin, json={"technician_id": 2.0}).status_code == 200


def test_update_missing_and_invalid_body(client, login):
    admin = _admin(login)
    path = _create(client, admin)
    _error(
        client.patch("/api/tickets/999", headers=admin, json={}),
        404, "Solicitud no encontrada.",
    )
    _error(client.patch(path, headers=admin, content="["), 400, "JSON no válido.")
    _error(
        client.patch(path, headers=admin, content=" " * 20001),
        413, "Solicitud demasiado grande.",
    )


def test_update_rolls_back_when_history_write_fails(client, login):
    admin = _admin(login)
    path = _create(client, admin)
    before = client.get(path, headers=admin).json()
    user = UserResponse.model_validate(client.get("/api/me", headers=admin).json())
    with closing(connect()) as connection, connection:
        connection.execute(
            """
            CREATE TRIGGER fail_note BEFORE INSERT ON ticket_history
            WHEN NEW.event LIKE 'Nota:%'
            BEGIN SELECT RAISE(ABORT, 'Prueba de rollback'); END
            """
        )
        try:
            TicketService(TicketRepository(connection)).update(
                user, before["ticket"]["id"],
                {"status": "En proceso", "note": "No debe guardarse"},
            )
        except IntegrityError:
            pass
        else:
            raise AssertionError("Se esperaba un error al guardar el historial.")
    assert client.get(path, headers=admin).json() == before


def test_update_routes_in_openapi(client):
    paths = client.get("/openapi.json").json()["paths"]
    assert "patch" in paths["/api/tickets/{ticket_id}"]
    assert "get" in paths["/api/technicians"]
    schema = paths["/api/tickets/{ticket_id}"]["patch"]["requestBody"]["content"]
    assert set(schema["application/json"]["schema"]["properties"]) == {
        "status", "priority", "technician_id", "note",
    }
