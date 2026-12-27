def test_health(client):
    assert client.get("/api/health").json() == {"status": "ok"}


def test_web_is_served(client):
    assert "SupportFlow" in client.get("/").text


def test_login_and_profile(client, login):
    headers = login("admin@techdesk.test", "DemoAdmin123")
    response = client.get("/api/me", headers=headers)
    assert response.status_code == 200
    assert response.json()["role"] == "admin"


def test_wrong_password_is_rejected(client):
    data = {"email": "admin@techdesk.test", "password": "incorrecta"}
    response = client.post("/api/login", json=data)
    assert response.status_code == 401
    assert response.json() == {"error": "Credenciales incorrectas."}


def test_invalid_body_uses_error_format(client):
    response = client.post("/api/login", json={})
    assert response.status_code == 400
    assert "error" in response.json()


def test_protected_route_requires_session(client):
    assert client.get("/api/me").status_code == 401


def test_logout_invalidates_token(client, login):
    headers = login("docente@techdesk.test", "DemoDoc123")
    assert client.post("/api/logout", headers=headers).status_code == 200
    assert client.get("/api/me", headers=headers).status_code == 401