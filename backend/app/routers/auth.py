from fastapi import APIRouter

from app.dependencies import AuthServiceDep, CurrentUser, Sessions, Token
from app.schemas.auth import LoginRequest, LoginResponse, UserResponse

router = APIRouter(prefix="/api", tags=["Autenticación"])


@router.post("/login")
def login(data: LoginRequest, service: AuthServiceDep) -> LoginResponse:
    return service.login(data.email, data.password)


@router.post("/logout")
def logout(_: CurrentUser, token: Token, sessions: Sessions) -> dict[str, bool]:
    sessions.remove(token)
    return {"ok": True}


@router.get("/me")
def me(user: CurrentUser) -> UserResponse:
    return user