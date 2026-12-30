import pytest
from fastapi.testclient import TestClient

from app.dependencies import get_login_limiter
from app.main import app
from app.services.login_limiter import LoginLimiter


@pytest.fixture
def client(tmp_path, monkeypatch):
    monkeypatch.setenv("DB_PATH", str(tmp_path / "test.sqlite"))
    limiter = LoginLimiter()  # Cada prueba empieza sin intentos fallidos.
    monkeypatch.setitem(app.dependency_overrides, get_login_limiter, lambda: limiter)
    with TestClient(app) as test_client:
        yield test_client


@pytest.fixture
def login(client):
    def _login(email: str, password: str) -> dict[str, str]:
        response = client.post("/api/login", json={"email": email, "password": password})
        return {"Authorization": f"Bearer {response.json()['token']}"}

    return _login