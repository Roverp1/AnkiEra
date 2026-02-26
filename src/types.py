from typing import TypedDict

class Citation(TypedDict):
    note_body: str
    note_extra: str
    note_uri: str
    note_modified_time: int

class BookData(TypedDict):
    doc_title: str

class Book(TypedDict):
    data: BookData
    citations: list[Citation]

class LibraryJson(TypedDict):
    docs: list[Book]
