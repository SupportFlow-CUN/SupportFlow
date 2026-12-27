import sqlite3


class UserRepository:
    def __init__(self, connection: sqlite3.Connection):
        self._connection = connection

    def find_by_email(self, email: str) -> sqlite3.Row | None:
        return self._connection.execute(
            "SELECT * FROM users WHERE email = ?", (email,)
        ).fetchone()