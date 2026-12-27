import sqlite3
from typing import Annotated

from fastapi import Depends
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

from app.core.database import get_connection
from app.core.errors import AppError
from app.repositories.user_repository import UserRepository
from app.schemas.auth import UserResponse
from app.services.auth_service import AuthService
from app.services.session_store import SessionStore

_sessions = SessionStore()
_bearer = HTTPBearer(auto_error=False)


def get_sessions() -> SessionStore:
    return _sessions


Connection = Annotated[sqlite3.Connection, Depends(get_connection)]
Sessions = Annotated[SessionStore, Depends(get_sessions)]
Credentials = Annotated[HTTPAuthorizationCredentials | None, Depends(_bearer)]


def get_token(credentials: Credentials) -> str:
    return credentials.credentials if credentials else ""


Token = Annotated[str, Depends(get_token)]


def get_current_user(token: Token, sessions: Sessions) -> UserResponse:
    user = sessions.find_user(token)
    if user is None:
        raise AppError(401, "Inicia sesión para continuar.")
    return user


def get_auth_service(connection: Connection, sessions: Sessions) -> AuthService:
    return AuthService(UserRepository(connection), sessions)


CurrentUser = Annotated[UserResponse, Depends(get_current_user)]
AuthServiceDep = Annotated[AuthService, Depends(get_auth_service)]