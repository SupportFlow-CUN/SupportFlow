import codecs
import json
from typing import Annotated, Any

from fastapi import APIRouter, Depends, Request

from app.core.errors import AppError
from app.dependencies import Connection, CurrentUser
from app.repositories.ticket_repository import TicketRepository
from app.schemas.tickets import TicketCreate, TicketDetailResponse, TicketResponse
from app.services.ticket_service import TicketService, utf16_length

router = APIRouter(prefix="/api/tickets", tags=["Solicitudes"])


def get_ticket_service(connection: Connection) -> TicketService:
    return TicketService(TicketRepository(connection))


TicketServiceDep = Annotated[TicketService, Depends(get_ticket_service)]


def _invalid_constant(value: str):
    raise ValueError(f"Constante JSON no válida: {value}")


async def read_ticket_data(request: Request, _: CurrentUser) -> dict[str, Any]:
    # Leemos el JSON después de autenticar, con el límite del servidor Node.js.
    decoder = codecs.getincrementaldecoder("utf-8")(errors="replace")
    parts = []
    length = 0
    async for chunk in request.stream():
        part = decoder.decode(chunk)
        length += utf16_length(part)
        if length > 20000:
            raise AppError(413, "Solicitud demasiado grande.")
        parts.append(part)
    tail = decoder.decode(b"", final=True)
    if length + utf16_length(tail) > 20000:
        raise AppError(413, "Solicitud demasiado grande.")
    parts.append(tail)
    try:
        data = json.loads("".join(parts), parse_constant=_invalid_constant)
    except (ValueError, RecursionError) as exc:
        raise AppError(400, "JSON no válido.") from exc
    if not isinstance(data, dict):
        raise AppError(400, "JSON no válido.")
    return data


TicketData = Annotated[dict[str, Any], Depends(read_ticket_data)]


@router.get("")
def list_tickets(user: CurrentUser, service: TicketServiceDep) -> list[TicketResponse]:
    return service.list_tickets(user)


@router.post(
    "",
    status_code=201,
    openapi_extra={
        "requestBody": {
            "required": True,
            "content": {"application/json": {"schema": TicketCreate.model_json_schema()}},
        }
    },
)
def create_ticket(
    user: CurrentUser, data: TicketData, service: TicketServiceDep
) -> TicketResponse:
    return service.create(user, data)


@router.get("/{ticket_id:int}")
def get_ticket(
    ticket_id: int, user: CurrentUser, service: TicketServiceDep
) -> TicketDetailResponse:
    return service.detail(user, ticket_id)
