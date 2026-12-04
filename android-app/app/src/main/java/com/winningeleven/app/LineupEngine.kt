package com.winningeleven.app

import java.text.Normalizer
import kotlin.math.max
import kotlin.math.min

object LineupEngine {

    private val squadreAlias = mapOf(
        "fc internazionale" to "inter",
        "internazionale" to "inter",
        "ac milan" to "milan",
        "juve" to "juventus",
        "ssc napoli" to "napoli",
        "as roma" to "roma",
        "ss lazio" to "lazio",
        "acf fiorentina" to "fiorentina",
        "hellas verona" to "verona"
    )

    fun normalizzaTesto(input: String): String {
        val senzaAccenti = Normalizer.normalize(input, Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return senzaAccenti
            .lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun normalizzaSquadra(squadra: String): String {
        val base = normalizzaTesto(squadra)
        return squadreAlias[base] ?: base
    }

        fun calcolaProbabilitaRosa(
        rosa: List<GiocatoreRosa>,
        probabili: List<GiocatoreProbabile>,
        pesi: PesiFonti
    ): List<RisultatoSquadra> {
        val mappaPesi = pesi.mappaCompleta()

        return rosa.map { membroRosa ->
            val sqRosa = normalizzaSquadra(membroRosa.squadra)
            val nomeRosa = normalizzaTesto(membroRosa.nome)
            val cognomeRosa = nomeRosa.substringBefore(" ").trim()

            val match = probabili.firstOrNull { cand ->
                val sqCand = normalizzaSquadra(cand.squadra)
                val nomeCand = normalizzaTesto(cand.nome)

                val squadraOk = sqRosa.isBlank() || sqCand == sqRosa
                val nomeOk = nomeCand == nomeRosa ||
                    nomeCand.contains(nomeRosa) ||
                    nomeRosa.contains(nomeCand) ||
                    (cognomeRosa.length >= 4 && (nomeCand == cognomeRosa || nomeCand.startsWith("$cognomeRosa ") || nomeCand.contains(" $cognomeRosa")))

                squadraOk && nomeOk
            }

            if (match == null) {
                RisultatoSquadra(
                    giocatore = GiocatoreProbabile(
                        nome = membroRosa.nome,
                        squadra = membroRosa.squadra,
                        ruolo = membroRosa.ruolo,
                        probMedia = 0.0,
                        fontiAttive = 0,
                        fontiTitolari = 0,
                        fonti = emptyMap()
                    ),
                    nellaRosa = true,
                    probPesata = 0.0,
                    fontiDisponibili = 0,
                    fontiTitolari = 0,
                    statoSintetico = "Nessun dato"
                )
            } else {
                var sommaPesata = 0.0
                var sommaPesi = 0.0
                var fontiDisponibili = 0
                var fontiTitolari = 0

                match.fonti.forEach { (codiceFonte, dettaglio) ->
                    val peso = mappaPesi[codiceFonte.lowercase()] ?: 1.0
                    if (peso > 0.0) {
                        val valClip = min(100.0, max(0.0, dettaglio.valore))
                        sommaPesata += valClip * peso
                        sommaPesi += peso
                        fontiDisponibili += 1
                        if (valClip >= 60.0) {
                            fontiTitolari += 1
                        }
                    }
                }

                val probPesata = if (sommaPesi > 0.0) {
                    kotlin.math.round((sommaPesata / sommaPesi) * 10.0) / 10.0
                } else {
                    match.probMedia
                }

                val statoSintetico = when {
                    fontiDisponibili == 0 -> "Nessun dato"
                    probPesata >= 75.0 -> "Titolare probabile"
                    probPesata >= 45.0 -> "Ballottaggio"
                    probPesata > 0.0 -> "Panchina / Rischio"
                    else -> "Indisponibile"
                }

                RisultatoSquadra(
                    giocatore = match.copy(
                        nome = membroRosa.nome,
                        squadra = if (membroRosa.squadra.isNotBlank()) membroRosa.squadra else match.squadra,
                        ruolo = if (match.ruolo.isBlank()) membroRosa.ruolo else match.ruolo
                    ),
                    nellaRosa = true,
                    probPesata = probPesata,
                    fontiDisponibili = fontiDisponibili,
                    fontiTitolari = fontiTitolari,
                    statoSintetico = statoSintetico
                )
            }
        }.sortedByDescending { it.probPesata }
    }


    fun estraiTopUndici(classifica: List<RisultatoSquadra>, dimensione: Int = 11): List<RisultatoSquadra> {
        return classifica.take(dimensione)
    }
}
