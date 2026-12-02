import re
import unicodedata
from rapidfuzz import fuzz
from sources.base import VoceFormazione


SQUADRA_ALIASES = {
    "inter": "Inter",
    "fc internazionale": "Inter",
    "internazionale": "Inter",
    "milan": "Milan",
    "ac milan": "Milan",
    "juventus": "Juventus",
    "juve": "Juventus",
    "napoli": "Napoli",
    "ssc napoli": "Napoli",
    "atalanta": "Atalanta",
    "roma": "Roma",
    "as roma": "Roma",
    "lazio": "Lazio",
    "ss lazio": "Lazio",
    "fiorentina": "Fiorentina",
    "acf fiorentina": "Fiorentina",
    "bologna": "Bologna",
    "torino": "Torino",
    "como": "Como",
    "genoa": "Genoa",
    "cagliari": "Cagliari",
    "udinese": "Udinese",
    "empoli": "Empoli",
    "verona": "Verona",
    "hellas verona": "Verona",
    "parma": "Parma",
    "lecce": "Lecce",
    "monza": "Monza",
    "venezia": "Venezia",
    "cremonese": "Cremonese",
    "sassuolo": "Sassuolo",
    "pisa": "Pisa",
}


def strip_accents(testo: str) -> str:
    nfkd = unicodedata.normalize("NFKD", testo)
    return "".join(ch for ch in nfkd if not unicodedata.combining(ch))


def normalizza_squadra(squadra: str) -> str:
    pulita = re.sub(r"[^a-z0-9\s]", " ", strip_accents(squadra).lower()).strip()
    pulita = re.sub(r"\s+", " ", pulita)
    if pulita in SQUADRA_ALIASES:
        return SQUADRA_ALIASES[pulita]
    for alias, canonica in SQUADRA_ALIASES.items():
        if alias in pulita:
            return canonica
    return squadra.strip().title()


def normalizza_nome(nome: str) -> str:
    pulito = re.sub(r"[^a-z0-9\s]", " ", strip_accents(nome).lower()).strip()
    pulito = re.sub(r"\s+", " ", pulito)
    return pulito


def aggrega_fonti(
    raccolta: dict[str, list[VoceFormazione]],
    pesi: dict[str, float],
) -> list[dict]:
    # Mappa: (squadra_canonica, chiave_nome) -> record giocatore
    aggregati: dict[tuple[str, str], dict] = {}

    for nome_fonte, voci in raccolta.items():
        peso_fonte = float(pesi.get(nome_fonte, 1.0))
        if peso_fonte <= 0:
            continue

        for voce in voci:
            squadra_canon = normalizza_squadra(voce.squadra)
            nome_norm = normalizza_nome(voce.nome)
            if not nome_norm or not squadra_canon:
                continue

            # Cerca match esatto nella stessa squadra oppure fuzzy molto alto (>= 88)
            chiave_match = None
            for (sq_esistente, nome_esistente) in aggregati.keys():
                if sq_esistente != squadra_canon:
                    continue
                if nome_esistente == nome_norm:
                    chiave_match = (sq_esistente, nome_esistente)
                    break
                if fuzz.token_sort_ratio(nome_esistente, nome_norm) >= 88:
                    chiave_match = (sq_esistente, nome_esistente)
                    break

            if chiave_match is None:
                chiave_match = (squadra_canon, nome_norm)
                aggregati[chiave_match] = {
                    "nome": voce.nome.strip(),
                    "squadra": squadra_canon,
                    "ruolo": voce.ruolo or "C",
                    "fonti": {},
                }
            elif voce.ruolo and aggregati[chiave_match].get("ruolo") in (None, "", "C"):
                aggregati[chiave_match]["ruolo"] = voce.ruolo

            valore_clip = max(0.0, min(100.0, float(voce.valore)))
            aggregati[chiave_match]["fonti"][nome_fonte] = {
                "valore": round(valore_clip, 1),
                "stato": voce.stato_grezzo or ("Titolare" if valore_clip >= 60 else "Panchina/Out"),
            }

    risultato: list[dict] = []
    for (_, _), entry in aggregati.items():
        somma_pesata = 0.0
        somma_pesi = 0.0
        fonti_attive = 0
        fonti_titolari = 0

        for fonte_cod, info in entry["fonti"].items():
            val = float(info["valore"])
            p = float(pesi.get(fonte_cod, 1.0))
            somma_pesata += val * p
            somma_pesi += p
            fonti_attive += 1
            if val >= 60.0:
                fonti_titolari += 1

        prob_media = round(somma_pesata / somma_pesi, 1) if somma_pesi > 0 else 0.0
        risultato.append({
            "nome": entry["nome"],
            "squadra": entry["squadra"],
            "ruolo": entry["ruolo"],
            "prob_media": prob_media,
            "fonti_attive": fonti_attive,
            "fonti_titolari": fonti_titolari,
            "fonti": entry["fonti"],
        })

    risultato.sort(key=lambda item: item["prob_media"], reverse=True)
    return risultato
