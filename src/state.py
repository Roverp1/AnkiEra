import sqlite3
import time
from typing import cast

from src.types import Citation


def init_db() -> None:
    with sqlite3.connect("state.db") as conn:
        cursor = conn.cursor()

        _ = cursor.execute("""
            CREATE TABLE IF NOT EXISTS processed_citations (
                note_uri TEXT,
                note_modified_time INTEGER,
                book_title TEXT,
                processed_at INTEGER,
                PRIMARY KEY (note_uri, note_modified_time)
            )
        """)

def is_processed(citation: Citation) -> bool:
    with sqlite3.connect("state.db") as conn:
        cursor = conn.cursor()

        _ = cursor.execute("""
            SELECT 1 FROM processed_citations
            WHERE note_uri = ? AND note_modified_time = ?
        """, (citation["note_uri"], citation["note_modified_time"]))

        result = cast(tuple[int] | None, cursor.fetchone())
        if result is None:
            return False
        else:
            return True

def mark_processed(citation: Citation, book_title: str) -> None:
    with sqlite3.connect("state.db") as conn:
        cursor = conn.cursor()

        _ = cursor.execute("""
            INSERT INTO processed_citations
            (note_uri, note_modified_time, book_title, processed_at)
            VALUES (?, ?, ?, ?)
        """, (citation["note_uri"], citation["note_modified_time"], book_title, int(time.time())))
