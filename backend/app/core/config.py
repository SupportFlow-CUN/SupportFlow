import os
from pathlib import Path

ROOT_DIR = Path(__file__).resolve().parents[3]
WEB_DIR = ROOT_DIR / "web"
SCHEMA_PATH = ROOT_DIR / "database" / "schema.sql"
DEFAULT_DB_PATH = ROOT_DIR / "data" / "supportflow.sqlite"
SESSION_HOURS = 8
MAX_LOGIN_ATTEMPTS = 5
LOGIN_LOCK_MINUTES = 15


def database_path() -> Path:
    return Path(os.getenv("DB_PATH", str(DEFAULT_DB_PATH)))