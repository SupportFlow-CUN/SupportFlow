from app.core.errors import AppError
from app.core.security import verify_password
from app.repositories.user_repository import UserRepository
from app.schemas.auth import LoginResponse, UserResponse
from app.services.session_store import SessionStore


class AuthService:
    def __init__(self, users: UserRepository, sessions: SessionStore):
        self._users = users
        self._sessions = sessions

    def login(self, email: str, password: str) -> LoginResponse:
        row = self._users.find_by_email(email.strip().lower())
        if row is None or not verify_password(password, row["password_hash"]):
            raise AppError(401, "Credenciales incorrectas.")
        user = UserResponse(id=row["id"], name=row["name"], email=row["email"], role=row["role"])
        return LoginResponse(token=self._sessions.create(user), user=user)