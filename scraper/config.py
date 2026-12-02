FONTI_NOMI = [
    "gazzetta",
    "fantacalcio",
    "sos_fanta",
    "fanta_piu_3",
    "sky_sport",
    "tutto_il_calcio",
]

PESI_DEFAULT = {
    "gazzetta": 1.0,
    "fantacalcio": 1.0,
    "sos_fanta": 1.0,
    "fanta_piu_3": 1.0,
    "sky_sport": 1.0,
    "tutto_il_calcio": 1.0,
}

VALORI_STATO = {
    "titolare": 90.0,
    "ballottaggio": 60.0,
    "panchina": 25.0,
    "indisponibile": 0.0,
}

URL_FONTI = {
    "gazzetta": "https://www.gazzetta.it/calcio/probabili-formazioni/",
    "fantacalcio": "https://www.fantacalcio.it/probabili-formazioni-serie-a",
    "sos_fanta": "https://www.sosfanta.com/probabili-formazioni/",
    "fanta_piu_3": "https://www.fantapiu3.com/probabili-formazioni-fantacalcio.asp",
    "sky_sport": "https://sport.sky.it/calcio/serie-a/probabili-formazioni",
    "tutto_il_calcio": "",
}

HEADERS = {
    "User-Agent": (
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
        "AppleWebKit/537.36 (KHTML, like Gecko) "
        "Chrome/131.0.0.0 Safari/537.36"
    ),
    "Accept-Language": "it-IT,it;q=0.9,en;q=0.8",
}
