import re
from bs4 import BeautifulSoup
import requests
from config import HEADERS, VALORI_STATO
from sources.base import FonteScraper, VoceFormazione


def estrai_percentuale(testo: str) -> float | None:
    match = re.search(r"(\d{1,3}(?:[.,]\d+)?)\s*%", testo)
    if not match:
        return None
    val = float(match.group(1).replace(",", "."))
    return max(0.0, min(100.0, val))


def testo_a_valore(testo: str, default_titolare: float = 90.0) -> tuple[float | None, str]:
    grezzo = " ".join(testo.split()).strip()
    low = grezzo.lower()

    pct = estrai_percentuale(low)
    if pct is not None:
        return pct, grezzo

    if any(k in low for k in ("infortun", "squalif", "indisponib", "out", "ko", "lungodeg")):
        return VALORI_STATO["indisponibile"], grezzo

    if "ballott" in low or "/" in low:
        return VALORI_STATO["ballottaggio"], grezzo

    if any(k in low for k in ("panch", "subentr", "riserv")):
        return VALORI_STATO["panchina"], grezzo

    if any(k in low for k in ("titolar", "probabile", "certo", "in campo")):
        return default_titolare, grezzo

    return None, grezzo


class BaseSixSourceParser(FonteScraper):
    def __init__(self, url: str, timeout: int = 15):
        self.url = url
        self.timeout = timeout

    def _get_soup(self) -> BeautifulSoup:
        resp = requests.get(self.url, headers=HEADERS, timeout=self.timeout)
        resp.raise_for_status()
        return BeautifulSoup(resp.text, "html.parser")


class FantacalcioParser(BaseSixSourceParser):
    nome_fonte = "fantacalcio"

    def fetch(self) -> list[VoceFormazione]:
        soup = self._get_soup()
        voci: list[VoceFormazione] = []
        for blocco_sq in soup.select("[data-team], .team-lineup, .probabili-team"):
            sq_el = blocco_sq.select_one("h2, h3, .team-name")
            squadra = (blocco_sq.get("data-team") or (sq_el.get_text(strip=True) if sq_el else "")).strip()
            for item in blocco_sq.select(".player-row, .giocatore, li"):
                txt = item.get_text(" ", strip=True)
                if not txt or len(txt) < 2:
                    continue
                pct = estrai_percentuale(txt)
                nome = re.sub(r"\d{1,3}(?:[.,]\d+)?\s*%.*$", "", txt).strip(" ·-–:")
                if nome and squadra:
                    val = pct if pct is not None else VALORI_STATO["titolare"]
                    voci.append(VoceFormazione(nome=nome, squadra=squadra, ruolo=None, valore=val, stato_grezzo=txt))
        return voci


class SosFantaParser(BaseSixSourceParser):
    nome_fonte = "sos_fanta"

    def fetch(self) -> list[VoceFormazione]:
        soup = self._get_soup()
        voci: list[VoceFormazione] = []
        for card in soup.select(".team-box, .probabili-card, article"):
            sq_el = card.select_one(".team-title, h2, h3")
            if not sq_el:
                continue
            squadra = sq_el.get_text(strip=True)
            for row in card.select("li, .player, tr"):
                txt = row.get_text(" ", strip=True)
                val, stato = testo_a_valore(txt, default_titolare=90.0)
                if val is not None:
                    nome = re.sub(r"^\d{1,3}(?:[.,]\d+)?\s*%", "", txt)
                    nome = re.sub(r"\d{1,3}(?:[.,]\d+)?\s*%$", "", nome).strip(" ·-–:")
                    if nome:
                        voci.append(VoceFormazione(nome=nome, squadra=squadra, ruolo=None, valore=val, stato_grezzo=stato))
        return voci


class GazzettaParser(BaseSixSourceParser):
    nome_fonte = "gazzetta"

    def fetch(self) -> list[VoceFormazione]:
        soup = self._get_soup()
        voci: list[VoceFormazione] = []
        for box in soup.select(".probabili-squadra, .match-team, .team-sheet"):
            sq_el = box.select_one(".squadra-nome, .team-name, h3, h4")
            if not sq_el:
                continue
            squadra = sq_el.get_text(strip=True)
            titolari_els = box.select(".titolari li, .titolari .player, .lineup-starters li")
            for idx, el in enumerate(titolari_els[:11]):
                nome = el.get_text(" ", strip=True)
                if nome:
                    voci.append(VoceFormazione(nome=nome, squadra=squadra, ruolo=None, valore=90.0, stato_grezzo=f"Titolare #{idx+1}"))
            for el in box.select(".panchina li, .bench li"):
                nome = el.get_text(" ", strip=True)
                if nome:
                    voci.append(VoceFormazione(nome=nome, squadra=squadra, ruolo=None, valore=25.0, stato_grezzo="Panchina"))
            for el in box.select(".indisponibili li, .squalificati li, .out li"):
                nome = el.get_text(" ", strip=True)
                if nome:
                    voci.append(VoceFormazione(nome=nome, squadra=squadra, ruolo=None, valore=0.0, stato_grezzo="Indisponibile/Squalificato"))
        return voci


class FantaPiu3Parser(BaseSixSourceParser):
    nome_fonte = "fanta_piu_3"

    def fetch(self) -> list[VoceFormazione]:
        soup = self._get_soup()
        voci: list[VoceFormazione] = []
        for tr in soup.select("table tr"):
            cols = [c.get_text(" ", strip=True) for c in tr.select("td, th") if c.get_text(strip=True)]
            if len(cols) >= 2:
                squadra = cols[0]
                nome = cols[1]
                stato_col = cols[-1]
                val, stato = testo_a_valore(stato_col, default_titolare=90.0)
                if val is not None and nome:
                    voci.append(VoceFormazione(nome=nome, squadra=squadra, ruolo=None, valore=val, stato_grezzo=stato))
        return voci


class SkySportParser(BaseSixSourceParser):
    nome_fonte = "sky_sport"

    def fetch(self) -> list[VoceFormazione]:
        soup = self._get_soup()
        voci: list[VoceFormazione] = []
        for box in soup.select(".box-formazione, .team-lineup, .probabili-box"):
            sq_el = box.select_one("h2, h3, .title")
            if not sq_el:
                continue
            squadra = sq_el.get_text(strip=True)
            for idx, el in enumerate(box.select(".titolare, .xi-player, li.starter")[:11]):
                nome = el.get_text(" ", strip=True)
                if nome:
                    voci.append(VoceFormazione(nome=nome, squadra=squadra, ruolo=None, valore=90.0, stato_grezzo=f"Sky titolare #{idx+1}"))
            for el in box.select(".ballottaggio, .doubt"):
                nome = el.get_text(" ", strip=True)
                if nome:
                    voci.append(VoceFormazione(nome=nome, squadra=squadra, ruolo=None, valore=60.0, stato_grezzo="Ballottaggio Sky"))
        return voci


class TuttoIlCalcioParser(BaseSixSourceParser):
    nome_fonte = "tutto_il_calcio"

    def fetch(self) -> list[VoceFormazione]:
        soup = self._get_soup()
        voci: list[VoceFormazione] = []
        for section in soup.select("section, article, .squadra-box"):
            header = section.select_one("h2, h3, h4")
            if not header:
                continue
            squadra = header.get_text(strip=True)
            for el in section.select("li, p, .giocatore"):
                txt = el.get_text(" ", strip=True)
                val, stato = testo_a_valore(txt, default_titolare=90.0)
                if val is not None and len(txt) < 80:
                    nome = re.sub(r"\d{1,3}(?:[.,]\d+)?\s*%", "", txt).strip(" ·-–:")
                    if nome:
                        voci.append(VoceFormazione(nome=nome, squadra=squadra, ruolo=None, valore=val, stato_grezzo=stato))
        return voci
