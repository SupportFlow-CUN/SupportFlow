from app.core.errors import AppError
from app.core.security import verify_password
from app.repositories.user_repository import UserRepository
from app.schemas.auth import LoginResponse, UserResponse
from app.services.login_limiter import LoginLimiter
from app.services.session_store import SessionStore


class AuthService:
    def __init__(self, users: UserRepository, sessions: SessionStore, limiter: LoginLimiter):
        self._users = users
        self._sessions = sessions
        self._limiter = limiter

    def login(self, email: str, password: str) -> LoginResponse:
        email = email.strip().lower()
        self._limiter.ensure_allowed(email)
        row = self._users.find_by_email(email)
        if row is None or not verify_password(password, row["password_hash"]):
            self._limiter.record_failure(email)
            raise AppError(401, "Credenciales incorrectas.")
        self._limiter.reset(email)
        user = UserResponse(id=row["id"], name=row["name"], email=row["email"], role=row["role"])
        return LoginResponse(token=self._sessions.create(user), user=user)