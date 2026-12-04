package com.winningeleven.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DettaglioFonte(
    val valore: Double = 0.0,
    val stato: String = ""
)

data class Giocatore(
    val nome: String,
    val squadra: String = "",
    val ruolo: String = "",
    val probTitolarita: Double = 0.0,
    val fonti: Map<String, DettaglioFonte> = emptyMap()
)

data class RisultatoSquadra(
    val giocatore: Giocatore,
    val probPesata: Double,
    val statoSintetico: String
)

data class PesiFonti(
    val gazzetta: Double = 1.0,
    val fantacalcio: Double = 1.0,
    val sosFanta: Double = 1.0,
    val fantaPiu3: Double = 1.0,
    val skySport: Double = 1.0,
    val tuttoIlCalcio: Double = 1.0
)

data class RisultatoCaricamento(
    val giocatori: List<Giocatore>,
    val ultimoAggiornamento: String,
    val errore: String? = null
)

object LineupEngine {

    fun normalizzaTesto(testo: String): String {
        return testo
            .lowercase(Locale.ITALIAN)
            .replace(Regex("[^a-zàèéìòù0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun calcolaRisultati(
        giocatori: List<Giocatore>,
        pesi: PesiFonti
    ): List<RisultatoSquadra> {
        return giocatori.map { g ->
            val mappaPesi = mapOf(
                "gazzetta" to pesi.gazzetta,
                "fantacalcio" to pesi.fantacalcio,
                "sos_fanta" to pesi.sosFanta,
                "fanta_piu_3" to pesi.fantaPiu3,
                "sky_sport" to pesi.skySport,
                "tutto_il_calcio" to pesi.tuttoIlCalcio,
                "fantamenne" to 1.0
            )

            var sommaPesata = 0.0
            var sommaPesi = 0.0
            val stati = mutableListOf<String>()

            g.fonti.forEach { (chiave, dett) ->
                val peso = mappaPesi[chiave.lowercase(Locale.ITALIAN)] ?: 1.0
                if (peso > 0.0 && dett.valore > 0.0) {
                    sommaPesata += dett.valore * peso
                    sommaPesi += peso
                }
                if (dett.stato.isNotBlank()) {
                    stati.add(dett.stato.trim())
                }
            }

            val probFinale = when {
                sommaPesi > 0.0 -> (sommaPesata / sommaPesi).coerceIn(0.0, 100.0)
                g.probTitolarita > 0.0 -> g.probTitolarita.coerceIn(0.0, 100.0)
                else -> 50.0
            }

            val sintesi = if (stati.isNotEmpty()) {
                stati.distinct().joinToString(" · ")
            } else {
                quandoProbabilita(probFinale)
            }

            RisultatoSquadra(
                giocatore = g,
                probPesata = probFinale,
                statoSintetico = sintesi
            )
        }.sortedByDescending { it.probPesata }
    }

    fun estraiTopUndici(
        risultati: List<RisultatoSquadra>,
        limite: Int = 11
    ): List<RisultatoSquadra> {
        return risultati.sortedByDescending { it.probPesata }.take(limite)
    }

    private fun quandoProbabilita(prob: Double): String {
        return when {
            prob >= 75.0 -> "Titolare probabile"
            prob >= 45.0 -> "Ballottaggio"
            else -> "Panchina / Rischio"
        }
    }
}

class DataRepository(
    private val rosaUrl: String = DEFAULT_ROSA_URL,
    private val probabiliUrl: String = DEFAULT_PROBABILI_URL,
    private val gazzettaUrl: String = DEFAULT_GAZZETTA_URL,
    private val fantacalcioUrl: String = DEFAULT_FANTACALCIO_URL,
    private val fantamenneUrl: String = DEFAULT_FANTAMENNE_URL
) {

    companion object {
        const val DEFAULT_ROSA_URL =
            "https://raw.githubusercontent.com/GiordanoCaroscio/winning-eleven/main/data/rosa.json"
        const val DEFAULT_PROBABILI_URL =
            "https://raw.githubusercontent.com/GiordanoCaroscio/winning-eleven/main/data/probabili.json"
        const val DEFAULT_GAZZETTA_URL =
            "https://www.gazzetta.it/calcio/prob_form/"
        const val DEFAULT_FANTACALCIO_URL =
            "https://www.fantacalcio.it/probabili-formazioni-serie-a"
        const val DEFAULT_FANTAMENNE_URL =
            "http://fantamenne.altervista.org/rv.htm?Sq=7&Quot=1&Invia=++Vai++"
    }

    suspend fun caricaDati(usaFontiLive: Boolean = true): RisultatoCaricamento =
        withContext(Dispatchers.IO) {
            val timestamp = SimpleDateFormat("dd/MM HH:mm", Locale.ITALIAN).format(Date())
            val errori = mutableListOf<String>()

            val rosaRaw = runCatching { scaricaTestoHttp(rosaUrl) }.getOrElse {
                errori.add("Rosa JSON non raggiungibile")
                ""
            }
            val probabiliRaw = runCatching { scaricaTestoHttp(probabiliUrl) }.getOrElse {
                errori.add("Probabili JSON non raggiungibile")
                ""
            }

            var giocatori = parsificaGiocatori(rosaRaw, probabiliRaw)

            if (usaFontiLive && giocatori.isNotEmpty()) {
                val htmlGazzetta = runCatching { scaricaTestoHttp(gazzettaUrl) }.getOrElse { "" }
                val htmlFantacalcio = runCatching { scaricaTestoHttp(fantacalcioUrl) }.getOrElse { "" }
                val htmlFantamenne = runCatching { scaricaTestoHttp(fantamenneUrl) }.getOrElse { "" }

                val testoGazzetta = LineupEngine.normalizzaTesto(pulisciHtml(htmlGazzetta))
                val testoFantacalcio = LineupEngine.normalizzaTesto(pulisciHtml(htmlFantacalcio))
                val testoFantamenne = LineupEngine.normalizzaTesto(pulisciHtml(htmlFantamenne))

                giocatori = giocatori.map { g ->
                    val fontiAggiornate = g.fonti.toMutableMap()

                    estraiDettaglioPagina(g.nome, testoGazzetta, "Gazzetta")?.let {
                        fontiAggiornate["gazzetta
