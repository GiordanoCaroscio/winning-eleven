package com.winningeleven.app

import java.util.Locale

object LineupEngine {

    fun normalizzaTesto(testo: String): String {
        return testo.lowercase(Locale.ITALIAN)
            .replace(Regex("[^a-zàèéìòù0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun calcolaProbabilitaPesata(giocatore: Giocatore, pesi: PesiFonti): Double {
        var sommaPesata = 0.0
        var sommaPesi = 0.0

        giocatore.fonti.forEach { (chiave, dettaglio) ->
            val peso = when (chiave.lowercase(Locale.ITALIAN)) {
                "gazzetta" -> pesi.gazzetta
                "fantacalcio" -> pesi.fantacalcio
                "sos_fanta", "sosfanta", "sos fanta" -> pesi.sosFanta
                "fanta_piu_3", "fantapiu3", "fanta piu 3" -> pesi.fantaPiu3
                "sky_sport", "skysport", "sky sport" -> pesi.skySport
                "tutto_il_calcio", "tuttoilcalcio", "tutto il calcio" -> pesi.tuttoIlCalcio
                "fantamenne" -> 1.0
                else -> 1.0
            }
            if (peso > 0.0) {
                sommaPesata += dettaglio.valore.coerceIn(0.0, 100.0) * peso
                sommaPesi += peso
            }
        }

        return if (sommaPesi > 0.0) {
            (sommaPesata / sommaPesi).coerceIn(0.0, 100.0)
        } else {
            50.0
        }
    }

    fun calcolaStatoSintetico(giocatore: Giocatore, probPesata: Double): String {
        val testi = buildString {
            giocatore.fonti.forEach { (fonte, dett) ->
                if (dett.stato.isNotBlank()) {
                    append("$fonte: ${dett.stato} ")
                }
            }
        }.trim()

        if (testi.isNotBlank()) {
            val lower = testi.lowercase(Locale.ITALIAN)
            if (lower.contains("squal")) return "Squalificato"
            if (lower.contains("inf") || lower.contains("lesion") || lower.contains("ko")) {
                return "Infortunato"
            }
            return testi.take(45)
        }

        return when {
            probPesata >= 75.0 -> "Titolare probabile"
            probPesata >= 45.0 -> "Ballottaggio"
            else -> "Panchina"
        }
    }

    fun elaboraLista(giocatori: List<Giocatore>, pesi: PesiFonti): List<RisultatoSquadra> {
        return giocatori.map { giocatore ->
            val prob = calcolaProbabilitaPesata(giocatore, pesi)
            val stato = calcolaStatoSintetico(giocatore, prob)
            RisultatoSquadra(
                giocatore = giocatore,
                probPesata = prob,
                statoSintetico = stato
            )
        }.sortedByDescending { it.probPesata }
    }

    fun estraiTopUndici(risultati: List<RisultatoSquadra>, limite: Int = 11): List<RisultatoSquadra> {
        return risultati.sortedByDescending { it.probPesata }.take(limite)
    }
}
