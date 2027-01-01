import sqlite3
from collections.abc import Iterator
from contextlib import closing

from app.core.config import SCHEMA_PATH, database_path
from app.core.security import hash_password

DEMO_USERS = [
    ("Administración TI", "admin@techdesk.test", "DemoAdmin123", "admin"),
    ("Técnico de soporte", "tecnico@techdesk.test", "DemoTec123", "technician"),
    ("Docente de prueba", "docente@techdesk.test", "DemoDoc123", "requester"),
]


def connect() -> sqlite3.Connection:
    connection = sqlite3.connect(database_path(), check_same_thread=False)
    connection.row_factory = sqlite3.Row
    connection.execute("PRAGMA foreign_keys = ON")
    return connection


def get_connection() -> Iterator[sqlite3.Connection]:
    """Entrega una conexión por petición y la cierra al terminar."""
    with closing(connect()) as connection:
        yield connection


def initialize_database() -> None:
    database_path().parent.mkdir(parents=True, exist_ok=True)
    with closing(connect()) as connection, connection:
        connection.executescript(SCHEMA_PATH.read_text(encoding="utf-8"))
        if connection.execute("SELECT COUNT(*) FROM users").fetchone()[0] == 0:
            connection.executemany(
                "INSERT INTO users (name, email, password_hash, role) VALUES (?, ?, ?, ?)",
                [(name, email, hash_password(pw), role) for name, email, pw, role in DEMO_USERS],
            )