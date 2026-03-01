import sys

from src.anki_gen import generate_anki_deck
from src.llm import simplify_definition
from src.parser import parse_citations, find_latest_backup
from src.state import init_db, is_processed, mark_processed
from src.types import Card, Citation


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

    process_citations(book_title, filtered_citations)


def process_citations(book_title: str, citations: list[Citation]) -> None:
    cards: list[Card] = []

    for citation in citations:
        try:
            simplified_def = simplify_definition(citation)
            # print(f"simplified_def: {simplified_def}")
            card: Card = {
                    "word": citation["note_body"],
                    "definition": simplified_def["definition"],
                    "example_sentence": simplified_def["example"],
                    "image": ""
                    }
            cards.append(card)
            mark_processed(citation, book_title)
            # break
        except Exception as e:
            print(f"Failed to process citation '{citation["note_body"]}: {e}")
            continue

    if not cards:
        print("No cards were successfully created")
        return


    generated_deck_path = generate_anki_deck(book_title, cards)
    print(f"Anki deck generated at: {generated_deck_path}")



if __name__ == "__main__":
    main()

