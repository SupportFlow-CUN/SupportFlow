from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from starlette.exceptions import HTTPException


class AppError(Exception):
    def __init__(self, status_code: int, message: str):
        super().__init__(message)
        self.status_code = status_code
        self.message = message


def register_error_handlers(app: FastAPI) -> None:
    """Todos los errores usan el formato que esperan los clientes: {"error": "..."}."""

    @app.exception_handler(AppError)
    async def handle_app_error(_: Request, error: AppError):
        return JSONResponse({"error": error.message}, error.status_code)

    @app.exception_handler(RequestValidationError)
    async def handle_validation_error(_: Request, __: RequestValidationError):
        return JSONResponse({"error": "Los datos enviados no son válidos."}, 400)

    @app.exception_handler(HTTPException)
    async def handle_http_error(_: Request, error: HTTPException):
        message = "Ruta no encontrada." if error.status_code == 404 else str(error.detail)
        return JSONResponse({"error": message}, error.status_code)

    @app.exception_handler(Exception)
    async def handle_unexpected_error(_: Request, __: Exception):
        return JSONResponse({"error": "Error interno del servidor."}, 500)