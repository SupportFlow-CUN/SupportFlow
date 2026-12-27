import secrets
from datetime import UTC, datetime, timedelta

from app.core.config import SESSION_HOURS
from app.schemas.auth import UserResponse


class SessionStore:
    """Sesiones en memoria: se pierden al reiniciar y requieren un solo proceso."""

    def __init__(self):
        self._sessions: dict[str, tuple[UserResponse, datetime]] = {}

    def create(self, user: UserResponse) -> str:
        token = secrets.token_hex(32)
        self._sessions[token] = (user, datetime.now(UTC) + timedelta(hours=SESSION_HOURS))
        return token

    def find_user(self, token: str) -> UserResponse | None:
        user, expires_at = self._sessions.get(token, (None, None))
        if user is None or expires_at < datetime.now(UTC):
            self.remove(token)
            return None
        return user

    def remove(self, token: str) -> None:
        self._sessions.pop(token, None)