from abc import ABC, abstractmethod
from dataclasses import dataclass


@dataclass
class VoceFormazione:
    nome: str
    squadra: str
    ruolo: str | None
    valore: float
    stato_grezzo: str = ""


class FonteScraper(ABC):
    nome_fonte: str = "fonte"

    @abstractmethod
    def fetch(self) -> list[VoceFormazione]:
        """Restituisce l'elenco delle voci estratte per la fonte."""
        raise NotImplementedError
