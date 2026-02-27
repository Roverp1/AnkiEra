from datetime import datetime
import hashlib
from pathlib import Path
from typing import TypedDict
import genanki # pyright: ignore[reportMissingTypeStubs]


class Card(TypedDict):
    word: str
    definition: str
    example_sentence: str

def generate_anki_deck(book_title: str, cards: list[Card]) -> Path:
    POLISH_VOCAB_MODEL_ID = get_id("Vocabulary Model")
    book_id = get_id(book_title)
    
    vocabulary_model = genanki.Model(
        POLISH_VOCAB_MODEL_ID,
        "Polish Vocabulary",
        fields=[
            {"name": "Word"},
            {"name": "Definition"},
            {"name": "ExampleSentence"}
        ],
        templates=[
            {
                "name": "Card 1",
                "qfmt": "{{Word}}",
                "afmt": '{{FrontSide}}<hr id="answer">{{Definition}}<br><br>{{ExampleSentence}}>'
            }
        ]
    )

    book_deck = genanki.Deck(
        book_id,
        f"Polish::{book_title}"
    )

    for card in cards:
        card_note = genanki.Note(
            model=vocabulary_model,
            fields=[card["word"], card["definition"], card["example_sentence"]]
        )

        book_deck.add_note(card_note) # pyright: ignore[reportUnknownMemberType]

    output_path = Path("./result/")
    if not output_path.exists():
        print("Failed to found output path. Creating it at `./result/")
        output_path.mkdir(exist_ok=True)

    generated_file_path = output_path / f"{book_title}-{datetime.now().strftime('%Y-%m-%d_%H-%M-%S')}.apkg"

    genanki.Package(book_deck).write_to_file(generated_file_path) # pyright: ignore[reportUnknownMemberType]

    return generated_file_path


def get_id(name: str) -> int:
    return int(hashlib.md5(name.encode()).hexdigest()[:8], 16)
