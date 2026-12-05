package com.winningeleven.app

data class DettaglioFonte(
    val valore: Double = 0.0,
    val stato: String = ""
)

data class Giocatore(
    val nome: String,
    val squadra: String = "",
    val ruolo: String = "",
    val fonti: Map<String, DettaglioFonte> = emptyMap()
)

data class RisultatoSquadra(
    val giocatore: Giocatore,
    val probPesata: Double = 0.0,
    val statoSintetico: String = ""
)

data class PesiFonti(
    val gazzetta: Double = 1.0,
    val fantacalcio: Double = 1.0,
    val sosFanta: Double = 1.0,
    val fantaPiu3: Double = 1.0,
    val skySport: Double = 1.0,
    val tuttoIlCalcio: Double = 1.0
)

data class StatoDati(
    val risultati: List<RisultatoSquadra> = emptyList(),
    val ultimoAggiornamento: String = "",
    val errore: String? = null
)
