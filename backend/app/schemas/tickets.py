from typing import Literal, TypedDict

from pydantic import BaseModel, Field

Priority = Literal["Baja", "Media", "Alta", "Crítica"]
Category = Literal["Hardware", "Software", "Redes", "Cuentas y accesos", "Otros"]
Status = Literal["Abierta", "En proceso", "Resuelta", "Cerrada"]


class TicketUpdate(TypedDict, total=False):
    status: Status
    priority: Priority
    technician_id: int | None
    note: str


class TechnicianResponse(BaseModel):
    id: int
    name: str


class TicketCreate(BaseModel):
    title: str = Field(min_length=1, max_length=120)
    description: str = Field(min_length=1, max_length=1000)
    category: Category
    location: str = Field(min_length=1, max_length=100)
    priority: Priority


class TicketResponse(BaseModel):
    id: int
    title: str
    description: str
    category: str
    location: str
    priority: str
    status: str
    requester_id: int
    technician_id: int | None
    created_at: str
    updated_at: str
    requester_name: str
    technician_name: str | None


class HistoryResponse(BaseModel):
    id: int
    ticket_id: int
    actor_id: int
    event: str
    created_at: str
    actor_name: str


class TicketDetailResponse(BaseModel):
    ticket: TicketResponse
    history: list[HistoryResponse]
