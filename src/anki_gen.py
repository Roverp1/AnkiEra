from datetime import datetime
import hashlib
from pathlib import Path
import genanki # pyright: ignore[reportMissingTypeStubs]

from .types import Card

FONT_DIR = Path(__file__).parent.parent / "media" / "fonts"


def generate_anki_deck(book_title: str, cards: list[Card]) -> Path:
    POLISH_VOCAB_MODEL_ID = get_id("Vocabulary Model")
    book_id = get_id(book_title)
    
    vocabulary_model = genanki.Model(
        POLISH_VOCAB_MODEL_ID,
        "Polish Vocabulary",
        fields=[
            {"name": "Word"},
            {"name": "Definition"},
            {"name": "ExampleSentence"},
            {"name": "Image"}
        ],
        templates=[
            {
                "name": "Card 1",
                "qfmt": '<div class="word">{{Word}}</div>',
                "afmt": '''
                        {{FrontSide}}
                        <hr>
                        <div class="definition">{{Definition}}</div>
                        {{#Image}}<img class="card-image" src="{{Image}}">{{/Image}}
                        <div class="example">{{ExampleSentence}}</div>
                '''
            }
        ],

        css='''
            /* === FONTS === */
            @font-face {
                font-family: 'Futura PT';
                src: url('FuturaCyrillicBook.ttf');
                font-weight: normal;
            }
            @font-face {
                font-family: 'Futura PT';
                src: url('FuturaCyrillicBold.ttf');
                font-weight: bold;
            }
            @font-face {
                font-family: 'Custom Georgia';
                src: url('Georgia.ttf');
            }
            @font-face {
                font-family: 'Custom Georgia';
                src: url('Georgia.ttf');
                font-weight: bold;
            }

            /* === SOLARIZED LIGHT THEME - MINIMAL === */
            .card {
                font-family: 'Futura PT', Arial, sans-serif;
                font-size: 18px;
                text-align: center;
                color: #073642;
            }
            /* Front side - Word */
            .word {
                font-family: 'Custom Georgia', Georgia, serif;
                font-size: 32px;
                font-weight: bold;
                color: #cb4b16;
                margin: 20px 0;
                letter-spacing: 0.3px;
            }
            /* Horizontal rule */
            hr {
                border: 0;
                border-top: 1px solid #93a1a1;
                margin: 20px auto;
                width: 92%;
            }
            /* Back side - Definition */
            .definition {
                font-family: 'Futura PT', Arial, sans-serif;
                font-size: 20px;
                color: #2aa198;
                margin: 15px 0;
                line-height: 1.4;
                text-align: left;
            }
            /* Back side - Example sentence */
            .example {
                font-family: 'Custom Georgia', Georgia, serif;
                font-size: 16px;
                font-style: italic;
                color: #586e75;
                margin: 20px 0;
                line-height: 1.5;
                text-align: left;
                padding-left: 15px;
                border-left: 2px solid #93a1a1;
            }

            .example strong {
                font-weight: bold;
            }
            /* Image styling */
            .card-image {
                max-width: 350px;
                width: 85%;
                height: auto;
                margin: 20px 0;
                border-radius: 6px;
                box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
                display: block;
            }
            .card-image[src=""] {
              display: none !important;
            }
        '''
    )

    book_deck = genanki.Deck(
        book_id,
        f"Polish::{book_title}"
    )

    for card in cards:
        card_note = genanki.Note(
            model=vocabulary_model,
            fields=[card["word"], card["definition"], card["example_sentence"], card["image"]]
        )

        book_deck.add_note(card_note) # pyright: ignore[reportUnknownMemberType]

    output_path = Path("./result/")
    if not output_path.exists():
        print("Failed to found output path. Creating it at `./result/")
        output_path.mkdir(exist_ok=True)

    generated_file_path = output_path / f"{book_title}-{datetime.now().strftime('%Y-%m-%d_%H-%M-%S')}.apkg"

    package = genanki.Package(book_deck)
    
    media_files: list[Path] = []
    if FONT_DIR.exists():
        for font_file in FONT_DIR.glob("*.ttf"):
            media_files.append(font_file)
    
    if media_files:
        package.media_files = media_files
    
    package.write_to_file(generated_file_path) # pyright: ignore[reportUnknownMemberType]

    return generated_file_path


def get_id(name: str) -> int:
    return int(hashlib.md5(name.encode()).hexdigest()[:8], 16)
