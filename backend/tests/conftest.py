import pytest
from fastapi.testclient import TestClient

from app.main import app


@pytest.fixture
def client(tmp_path, monkeypatch):
    monkeypatch.setenv("DB_PATH", str(tmp_path / "test.sqlite"))
    with TestClient(app) as test_client:
        yield test_client


@pytest.fixture
def login(client):
    def _login(email: str, password: str) -> dict[str, str]:
        response = client.post("/api/login", json={"email": email, "password": password})
        return {"Authorization": f"Bearer {response.json()['token']}"}

    return _login