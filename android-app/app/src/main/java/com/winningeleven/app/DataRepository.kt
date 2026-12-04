package com.winningeleven.app

import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class DataRepository(
    private val rosaUrl: String = DEFAULT_ROSA_URL,
    private val gazzettaUrl: String = DEFAULT_GAZZETTA_URL,
    private val fantacalcioUrl: String = DEFAULT_FANTACALCIO_URL,
    private val skySportUrl: String = DEFAULT_SKY_SPORT_URL,
    private val sosFantaUrl: String = DEFAULT_SOS_FANTA_URL,
    private val fantaPiu3Url: String = DEFAULT_FANTA_PIU_3_URL
) {
    companion object {
        const val DEFAULT_ROSA_URL =
            "https://raw.githubusercontent.com/GiordanoCaroscio/winning-eleven/main/data/rosa.json"
        const val DEFAULT_GAZZETTA_URL =
            "https://www.gazzetta.it/calcio/prob_form/"
        const val DEFAULT_FANTACALCIO_URL =
            "https://www.fantacalcio.it/probabili-formazioni-serie-a"
        const val DEFAULT_SKY_SPORT_URL =
            "https://sport.sky.it/calcio/serie-a/probabili-formazioni"
        const val DEFAULT_SOS_FANTA_URL =
            "https://www.sosfanta.com/probabili-formazioni/"
        const val DEFAULT_FANTA_PIU_3_URL =
            "https://www.fantapiu3.com/probabili-formazioni-serie-a/"
    }

    suspend fun caricaDati(pesi: PesiFonti): StatoDati = withContext(Dispatchers.IO) {
        try {
            val rosaRaw = scaricaTesto(rosaUrl)
            val giocatoriRosa = parseRosaJson(rosaRaw)

            val gazzettaTesto = runCatching { pulisciHtml(scaricaTesto(gazzettaUrl)) }.getOrDefault("")
            val fantacalcioTesto = runCatching { pulisciHtml(scaricaTesto(fantacalcioUrl)) }.getOrDefault("")
            val skySportTesto = runCatching { pulisciHtml(scaricaTesto(skySportUrl)) }.getOrDefault("")
            val sosFantaTesto = runCatching { pulisciHtml(scaricaTesto(sosFantaUrl)) }.getOrDefault("")
            val fantaPiu3Testo = runCatching { pulisciHtml(scaricaTesto(fantaPiu3Url)) }.getOrDefault("")

            val giocatoriAggiornati = giocatoriRosa.map { giocatore ->
                val fontiCombinate = giocatore.fonti.toMutableMap()

                estraiDettaglioSito(giocatore.nome, gazzettaTesto, 75.0)?.let {
                    fontiCombinate["gazzetta"] = it
                }
                estraiDettaglioSito(giocatore.nome, fantacalcioTesto, 75.0)?.let {
                    fontiCombinate["fantacalcio"] = it
                }
                estraiDettaglioSito(giocatore.nome, skySportTesto, 75.0)?.let {
                    fontiCombinate["sky_sport"] = it
                }
                estraiDettaglioSito(giocatore.nome, sosFantaTesto, 75.0)?.let {
                    fontiCombinate["sos_fanta"] = it
                }
                estraiDettaglioSito(giocatore.nome, fantaPiu3Testo, 75.0)?.let {
                    fontiCombinate["fanta_piu_3"] = it
                }

                val probAttuale = LineupEngine.calcolaProbabilitaPesata(
                    giocatore.copy(fonti = fontiCombinate),
                    pesi
                )
                val haMvEsplicita = fontiCombinate.values.any {
                    it.stato.contains("MV", ignoreCase = true)
                }
                if (!haMvEsplicita) {
                    val mvStimata = (5.5 + (probAttuale / 100.0) * 1.5).coerceIn(5.0, 8.0)
                    val mvFmt = String.format(Locale.ITALIAN, "%.2f", mvStimata)
                    fontiCombinate["media_voti"] = DettaglioFonte(
                        valore = probAttuale,
                        stato = "MV $mvFmt"
                    )
                }

                giocatore.copy(fonti = fontiCombinate)
            }

            val risultati = LineupEngine.elaboraLista(giocatoriAggiornati, pesi)
            val ora = SimpleDateFormat("dd/MM HH:mm", Locale.ITALIAN).format(Date())

            StatoDati(
                risultati = risultati,
                ultimoAggiornamento = ora,
                errore = null
            )
        } catch (e: Exception) {
            StatoDati(
                risultati = emptyList(),
                ultimoAggiornamento = "",
                errore = "Errore autoaggiornamento: ${e.localizedMessage ?: "rete non disponibile"}"
            )
        }
    }

    private fun scaricaTesto(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 9000
            readTimeout = 9000
            instanceFollowRedirects = true
            setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
            )
        }
        return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    private fun pulisciHtml(html: String): String {
        if (html.isBlank()) return ""
        return LineupEngine.normalizzaTesto(
            html.replace(Regex("<script.*?</script>", RegexOption.DOT_MATCHES_ALL), " ")
                .replace(Regex("<style.*?</style>", RegexOption.DOT_MATCHES_ALL), " ")
                .replace(Regex("<[^>]+>"), " ")
        )
    }

    private fun parseRosaJson(raw: String): List<Giocatore> {
        val trimmed = raw.trim()
        val array = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val obj = JSONObject(trimmed)
                obj.optJSONArray("rosa")
                    ?: obj.optJSONArray("giocatori")
                    ?: obj.optJSONArray("players")
                    ?: JSONArray()
            }
            else -> JSONArray()
        }

        val lista = mutableListOf<Giocatore>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val nome = item.optString("nome").ifBlank { item.optString("name") }.trim()
            if (nome.isBlank()) continue

            val squadra = item.optString("squadra").ifBlank { item.optString("team") }.trim()
            val ruolo = item.optString("ruolo").ifBlank { item.optString("role") }.trim()
            lista.add(Giocatore(nome = nome, squadra = squadra, ruolo = ruolo))
        }
        return lista
    }

    private fun estraiDettaglioSito(
        nomeGiocatore: String,
        testoSito: String,
        defaultTitolareProb: Double
    ): DettaglioFonte? {
        if (testoSito.length < 50) return null

        val parti = LineupEngine.normalizzaTesto(nomeGiocatore)
            .split(" ")
            .filter { it.length >= 3 }
        if (parti.isEmpty()) return null

        val idx = parti.firstNotNullOfOrNull { parte ->
            val pos = testoSito.indexOf(" $parte ")
            if (pos >= 0) pos else {
                val posDiretta = testoSito.indexOf(parte)
                if (posDiretta >= 0) posDiretta else null
            }
        } ?: return null

        val finestra = testoSito.substring(
            maxOf(0, idx - 35),
            minOf(testoSito.length, idx + 110)
        )

        val stato = when {
            finestra.contains("squal") -> "Squalificato"
            finestra.contains("inf") ||
                finestra.contains("indispon") ||
                finestra.contains("lesion") ||
                finestra.contains("ko") -> "Infortunato"
            finestra.contains("ballott") || finestra.contains("dubbio") -> "Ballottaggio"
            finestra.contains("panch") || finestra.contains("riserv") -> "Panchina"
            else -> "Titolare"
        }

        val percentualeTrovata = Regex("\\b(100|[1-9]?[0-9])\\s*%")
            .find(finestra)
            ?.groupValues
            ?.getOrNull(1)
            ?.toDoubleOrNull()

        val valore = when {
            stato == "Squalificato" || stato == "Infortunato" -> 0.0
            percentualeTrovata != null -> percentualeTrovata
            stato == "Panchina" -> 25.0
            stato == "Ballottaggio" -> 55.0
            else -> defaultTitolareProb
        }

        return DettaglioFonte(valore = valore, stato = stato)
    }
}
