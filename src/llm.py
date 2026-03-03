from os import environ
from typing import TypedDict
from google import genai
from google.genai.types import GenerateContentConfig

from src.types import Citation

class LlmSimplifiedDefinitionResponse(TypedDict):
    definition: str
    example: str

def simplify_definition(citation: Citation) -> LlmSimplifiedDefinitionResponse:
    api_key = environ.get("GEMINI_API_KEY")
    if api_key is None:
        raise ValueError("GEMINI_API_KEY not found in environment")

    response_schema = GenerateContentConfig(
        response_mime_type="application/json",
        response_schema={
            "type": "object",
            "properties": {
                "definition": {"type": "string"},
                "example": {"type": "string"},
            },
            "required": ["definition", "example"]
        }
    )

    with genai.Client(api_key=api_key) as client:
        response = client.models.generate_content( # pyright: ignore[reportUnknownMemberType]
            model='gemini-2.5-flash-lite',
            config=response_schema,
            contents=f"""
Jesteś doświadczonym nauczycielem polskiego jako obcego (poziom B1-B2-C1). Twoim zadaniem jest stworzyć KRÓTKĄ, NATURALNĄ, codzienną definicję w języku polskim, która naprawdę pomaga zapamiętać i zrozumieć słowo na zawsze.

Zasady (bardzo ważne, trzymaj się ich ściśle):
- Maksymalnie 12-18 słów w definicji
- Używaj TYLKO prostego, potocznego, współczesnego polskiego – zero książkowego stylu, zero archaizmów, zero łaciny, zero „rzeczownik oznaczający…”
- Trzymaj się znaczenia podanego poniżej
- Nie wymieniaj 3-4 synonimów, nie pisz „czyli”, „oznacza też”, „w przenośni”
- Definicja ma być konkretna i trochę „życiowa” – najlepiej, żeby brzmiała jak coś, co powiedziałby native w rozmowie
- Na końcu DODAJ JEDNO bardzo proste, naturalne zdanie z tym słowem (najlepiej codzienne, nie z Wiedźmina, nie literackie)
- W przykładzie OBLIGATORYJNIE wyróżnij słowo pogrubieniem: <strong>słowo</strong>

Przykład:
    Z takim wejściem:
        słowo: przemądrzały
        definicja: formułujący swoje opinie w taki sposób, że sprawia wrażenie kogoś, kto jest przesadnie przekonany o własnej racji lub kto chce się popisać swoją mądrością lub wiedzą


    Tak ma wyglądać wynik:
        {{
            "definition": "taki, co udaje bardzo mądrego i wszystkich denerwuje swoim zachowaniem"
            "example": "Przestań być taki <strong>przemądrzały</strong>, nikt cię nie lubi, jak tak gadasz."
        }}

Teraz przetwórz to:
słowo: {citation["note_body"]}
definicja: {citation["note_extra"]}
"""
        )

        parsed_response = response.parsed
        if parsed_response is None:
            raise ConnectionError("Failed to get response from llm") # correct error type?

        if not isinstance(parsed_response, dict):
            raise TypeError(f"Expected dict response, got {type(parsed_response)}")

        result: LlmSimplifiedDefinitionResponse = {
            "definition": parsed_response["definition"],
            "example": parsed_response["example"],
        }


    return result
