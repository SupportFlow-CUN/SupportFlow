from concurrent.futures import ThreadPoolExecutor
from datetime import UTC, datetime, timedelta

import pytest

from app.core.config import LOGIN_LOCK_MINUTES, MAX_LOGIN_ATTEMPTS
from app.core.errors import AppError
from app.services.login_limiter import LoginLimiter

ADMIN = "admin@techdesk.test"
ADMIN_PASSWORD = "DemoAdmin123"


def _login(client, password, email=ADMIN):
    return client.post("/api/login", json={"email": email, "password": password})


def _fail(client, times, email=ADMIN):
    for _ in range(times):
        assert _login(client, "incorrecta", email).status_code == 401


def test_blocks_after_max_failed_attempts(client):
    _fail(client, MAX_LOGIN_ATTEMPTS)
    response = _login(client, ADMIN_PASSWORD)
    assert response.status_code == 429
    assert "Demasiados intentos" in response.json()["error"]


def test_block_ignores_email_case_and_spaces(client):
    _fail(client, MAX_LOGIN_ATTEMPTS)
    assert _login(client, ADMIN_PASSWORD, f" {ADMIN.upper()} ").status_code == 429


def test_unknown_email_is_also_blocked(client):
    email = "nadie@techdesk.test"
    _fail(client, MAX_LOGIN_ATTEMPTS, email)
    assert _login(client, "incorrecta", email).status_code == 429


def test_block_does_not_affect_other_users(client):
    _fail(client, MAX_LOGIN_ATTEMPTS)
    assert _login(client, "DemoTec123", "tecnico@techdesk.test").status_code == 200


def test_successful_login_resets_attempts(client):
    _fail(client, MAX_LOGIN_ATTEMPTS - 1)
    assert _login(client, ADMIN_PASSWORD).status_code == 200
    _fail(client, MAX_LOGIN_ATTEMPTS - 1)
    assert _login(client, ADMIN_PASSWORD).status_code == 200


def test_simultaneous_attempts_do_not_exceed_the_limit(client):
    requests = MAX_LOGIN_ATTEMPTS * 3
    with ThreadPoolExecutor(max_workers=requests) as executor:
        responses = list(executor.map(lambda _: _login(client, "incorrecta"), range(requests)))
    statuses = [response.status_code for response in responses]
    assert statuses.count(401) == MAX_LOGIN_ATTEMPTS
    assert statuses.count(429) == requests - MAX_LOGIN_ATTEMPTS


def test_block_ends_after_lock_time():
    current = datetime(2026, 12, 30, tzinfo=UTC)
    limiter = LoginLimiter(now=lambda: current)
    for _ in range(MAX_LOGIN_ATTEMPTS):
        limiter.register_attempt(ADMIN)

    current += timedelta(minutes=LOGIN_LOCK_MINUTES) - timedelta(seconds=1)
    with pytest.raises(AppError):
        limiter.register_attempt(ADMIN)

    current += timedelta(seconds=1)
    limiter.register_attempt(ADMIN)