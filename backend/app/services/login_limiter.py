from collections.abc import Callable
from datetime import UTC, datetime, timedelta
from threading import Lock

from app.core.config import LOGIN_LOCK_MINUTES, MAX_LOGIN_ATTEMPTS
from app.core.errors import AppError


def _utc_now() -> datetime:
    return datetime.now(UTC)


class LoginLimiter:
    """Cuenta los intentos fallidos por correo. En memoria, igual que SessionStore."""

    def __init__(self, now: Callable[[], datetime] = _utc_now):
        self._now = now
        self._lock = Lock()
        self._failures: dict[str, tuple[int, datetime]] = {}

    def register_attempt(self, email: str) -> None:
        """Comprueba el límite y cuenta el intento en un solo paso, antes de validar la clave."""
        with self._lock:
            self._remove_expired()
            attempts, _ = self._failures.get(email, (0, None))
            if attempts >= MAX_LOGIN_ATTEMPTS:
                raise AppError(
                    429,
                    "Demasiados intentos fallidos. "
                    f"Intenta de nuevo en {LOGIN_LOCK_MINUTES} minutos.",
                )
            expires_at = self._now() + timedelta(minutes=LOGIN_LOCK_MINUTES)
            self._failures[email] = (attempts + 1, expires_at)

    def reset(self, email: str) -> None:
        with self._lock:
            self._failures.pop(email, None)

    def _remove_expired(self) -> None:
        now = self._now()
        self._failures = {
            email: failure for email, failure in self._failures.items() if failure[1] > now
        }