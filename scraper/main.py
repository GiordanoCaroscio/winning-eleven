from datetime import datetime, timezone
import json
from pathlib import Path
import time

from config import FONTI_NOMI, PESI_DEFAULT, URL_FONTI
from normalizer import aggrega_fonti
from sources.base import FonteScraper, VoceFormazione
from sources.parsers_sei_fonti import (
    FantaPiu3Parser,
    FantacalcioParser,
    GazzettaParser,
    SkySportParser,
    SosFantaParser,
    TuttoIlCalcioParser,
)


def costruisci_connettori(urls: dict[str, str], timeout: int = 15) -> list[FonteScraper]:
    connettori: list[FonteScraper] = []

    if urls.get("gazzetta"):
        connettori.append(GazzettaParser(url=urls["gazzetta"], timeout=timeout))
    if urls.get("fantacalcio"):
        connettori.append(FantacalcioParser(url=urls["fantacalcio"], timeout=timeout))
    if urls.get("sos_fanta"):
        connettori.append(SosFantaParser(url=urls["sos_fanta"], timeout=timeout))
    if urls.get("fanta_piu_3"):
        connettori.append(FantaPiu3Parser(url=urls["fanta_piu_3"], timeout=timeout))
    if urls.get("sky_sport"):
        connettori.append(SkySportParser(url=urls["sky_sport"], timeout=timeout))
    if urls.get("tutto_il_calcio"):
        connettori.append(TuttoIlCalcioParser(url=urls["tutto_il_calcio"], timeout=timeout))

    return connettori


def raccogli_tutte_le_fonti(
    connettori: list[FonteScraper],
    delay_tra_fonti_sec: float = 1.5,
) -> dict[str, list[VoceFormazione]]:
    raccolta: dict[str, list[VoceFormazione]] = {nome: [] for nome in FONTI_NOMI}

    for idx, connettore in enumerate(connettori):
        nome = getattr(connettore, "nome_fonte", connettore.__class__.__name__)
        try:
            voci = connettore.fetch()
            raccolta[nome] = voci
            print(f"[OK] {nome}: {len(voci)} voci raccolte")
        except Exception as exc:
            raccolta[nome] = []
            print(f"[WARN] {nome} non disponibile o errore parsing: {exc}")

        if idx < len(connettori) - 1 and delay_tra_fonti_sec > 0:
            time.sleep(delay_tra_fonti_sec)

    return raccolta


def main() -> None:
    connettori = costruisci_connettori(URL_FONTI, timeout=15)
    raccolta = raccogli_tutte_le_fonti(connettori, delay_tra_fonti_sec=1.5)

    giocatori = aggrega_fonti(raccolta, PESI_DEFAULT)

    out_path = Path("data/probabili.json")
    out_path.parent.mkdir(parents=True, exist_ok=True)
    payload = {
        "updated_at": datetime.now(timezone.utc).isoformat(),
        "fonti_supportate": FONTI_NOMI,
        "giocatori": giocatori,
    }
    out_path.write_text(json.dumps(payload, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"Salvato {out_path} con {len(giocatori)} giocatori.")


if __name__ == "__main__":
    main()
