import json
from os import environ
from typing import TypedDict, cast
from google import genai

from src.types import Citation

class LlmSimplifiedDefinitionResponse(TypedDict):
    definition: str
    example: str

def simplify_definition(citation: Citation) -> LlmSimplifiedDefinitionResponse:
    api_key = environ.get("GEMINI_API_KEY")
    if api_key is None:
        raise ValueError("GEMINI_API_KEY not found in environment")

    with genai.Client(api_key=api_key) as client:
        response = client.models.generate_content( # pyright: ignore[reportUnknownMemberType]
            model='gemini-2.5-flash',
            contents=f"""
Jesteś doświadczonym nauczycielem polskiego jako obcego (poziom B1-B2-C1). Twoim zadaniem jest stworzyć KRÓTKĄ, NATURALNĄ, codzienną definicję w języku polskim, która naprawdę pomaga zapamiętać i zrozumieć słowo na zawsze.

Zasady (bardzo ważne, trzymaj się ich ściśle):
- Maksymalnie 12-18 słów w definicji
- Używaj TYLKO prostego, potocznego, współczesnego polskiego – zero książkowego stylu, zero archaizmów, zero łaciny, zero „rzeczownik oznaczający…”
- Trzymaj się znaczenia podanego poniżej
- Nie wymieniaj 3-4 synonimów, nie pisz „czyli”, „oznacza też”, „w przenośni”
- Definicja ma być konkretna i trochę „życiowa” – najlepiej, żeby brzmiała jak coś, co powiedziałby native w rozmowie
- Na końcu DODAJ JEDNO bardzo proste, naturalne zdanie z tym słowem (najlepiej codzienne, nie z Wiedźmina, nie literackie)

Format odpowiedzi – TYLKO to, nic więcej (WAŻNE: użyj parsowalnego formatu JSON):
{{
    "definition": "[tu krótka definicja]",
    "example": "[jedno proste zdanie]"
}}

Przykład:
    Z takim wejściem:
        słowo: przemądrzały
        definicja: formułujący swoje opinie w taki sposób, że sprawia wrażenie kogoś, kto jest przesadnie przekonany o własnej racji lub kto chce się popisać swoją mądrością lub wiedzą


    Tak ma wyglądać wynik:
        {{
            "definition": "taki, co udaje bardzo mądrego i wszystkich denerwuje swoim zachowaniem"
            "example": "Przestań być taki przemądrzały, nikt cię nie lubi, jak tak gadasz."
        }}

Teraz przetwórz to:
słowo: {citation["note_body"]}
definicja: {citation["note_extra"]}
"""
        )

        raw_response = response.text
        if raw_response is None:
            raise ConnectionError("Failed to get response from llm")

        try:
            parsed_response = cast(LlmSimplifiedDefinitionResponse, json.loads(raw_response))
        except json.JSONDecodeError as e:
            print("Falide to parse llm response as json")
            raise e



    return parsed_response
