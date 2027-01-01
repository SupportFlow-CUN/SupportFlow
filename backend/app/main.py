from contextlib import asynccontextmanager

from fastapi import FastAPI, Request
from fastapi.staticfiles import StaticFiles

from app.core.config import WEB_DIR
from app.core.database import initialize_database
from app.core.errors import register_error_handlers
from app.routers import auth, tickets


@asynccontextmanager
async def lifespan(_: FastAPI):
    initialize_database()
    yield


app = FastAPI(title="SupportFlow API", version="2.0.0", lifespan=lifespan)
register_error_handlers(app)


@app.middleware("http")
async def add_security_headers(request: Request, call_next):
    response = await call_next(request)
    response.headers["X-Content-Type-Options"] = "nosniff"
    response.headers["Referrer-Policy"] = "no-referrer"
    if request.url.path.startswith("/api/"):
        response.headers["Cache-Control"] = "no-store"
    elif request.url.path != "/docs":
        response.headers["Content-Security-Policy"] = (
            "default-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'"
        )
    return response


@app.get("/api/health", tags=["Estado"])
def health() -> dict[str, str]:
    return {"status": "ok"}


app.include_router(auth.router)
app.include_router(tickets.router)
app.include_router(tickets.technicians_router)
# Los routers nuevos van antes de esta línea: "/" captura el resto de las rutas.
app.mount("/", StaticFiles(directory=WEB_DIR, html=True), name="web")