import json
import zipfile
from pathlib import Path
import tempfile
from typing import cast

from .types import Citation, Book, LibraryJson

def find_latest_backup() -> Path | None:
    backup_dir = Path("./readera-backups/")
    if not backup_dir.exists():
        return None

    bak_files: list[Path] = []
    for file in backup_dir.iterdir():
        print(f"Foud file: {file}")
        if file.name.endswith(".bak"):
            bak_files.append(file)

    if len(bak_files) < 1:
        print("Failed to found any ReadEra backup files")
        return None

    sorted_bak_files = sorted(bak_files, key=lambda x: x.stat().st_mtime, reverse=True)

    latest_backup = sorted_bak_files[0]
    return latest_backup



def parse_citations(backup_path: Path, title: str) -> list[Citation]:
    if not zipfile.is_zipfile(backup_path):
        raise ValueError(f"Not a valid zipfile: {backup_path}")

    with tempfile.TemporaryDirectory() as tmp_dir:
        tmp_path = Path(tmp_dir)

        with zipfile.ZipFile(backup_path, "r") as zip_ref:
            zip_ref.extractall(tmp_path)

        library_json_path = tmp_path / "library.json"
        if not library_json_path.exists():
            raise FileNotFoundError("Failed to found library.json in extracted backup")

        with open(library_json_path, "r") as file:
            library_json: LibraryJson = cast(LibraryJson, json.load(file))

        docs = library_json["docs"]
        book: Book | None = None
        for doc in docs:
            if doc["data"]["doc_title"] == title:
                book = doc
                break

        if book is None:
            raise KeyError(f"Failed to find book in backup file {library_json_path}")

        citations = book["citations"]
        filtered_citations = [c for c in citations if "note_extra" in c]

        return filtered_citations

def process_citations(citations: list[Citation]) -> None:
    print("TODO: process citations")
