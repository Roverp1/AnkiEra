import sys

from src.parser import parse_citations, process_citations, find_latest_backup
from src.state import init_db, is_processed


def main():
    init_db()

    if len(sys.argv) < 2:
        print("Provide book title as first argument")
        sys.exit(1)
    book_title: str = sys.argv[1]

    backup_path = find_latest_backup()
    if backup_path is None:
        print("Failed to find latest backup")
        sys.exit(1)

    try:
        citations = parse_citations(backup_path, book_title)
    except Exception as e:
        print(f"Error: {e}")
        sys.exit(1)
        
    print(f"Found {len(citations)} citations")

    filtered_citations = [c for c in citations if not is_processed(c)]
    if not filtered_citations:
        print("No new citations found. Nothing to do...")
        sys.exit(0)

    print(f"Found {len(filtered_citations)} new citations")

    process_citations(citations)



if __name__ == "__main__":
    main()
