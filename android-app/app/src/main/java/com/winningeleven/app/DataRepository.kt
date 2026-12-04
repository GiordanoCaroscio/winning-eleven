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
    private val probabiliUrl: String = DEFAULT_PROBABILI_URL,
    private val giornataUrl: String = DEFAULT_GIORNATA_URL,
    private val gazzettaUrl: String = DEFAULT_GAZZETTA_URL,
    private val fantacalcioUrl: String = DEFAULT_FANTACALCIO_URL,
    private val fantamenneUrl: String = DEFAULT_FANTAMENNE_URL
) {
    companion object {
        const val DEFAULT_ROSA_URL =
            "https://raw.githubusercontent.com/GiordanoCaroscio/winning-eleven/main/data/rosa.json"
        const val DEFAULT_PROBABILI_URL =
            "https://raw.githubusercontent.com/GiordanoCaroscio/winning-eleven/main/data/probabili.json"
        const val DEFAULT_GIORNATA_URL =
            "https://raw.githubusercontent.com/GiordanoCaroscio/winning-eleven/main/data/giornata.json"
        const val DEFAULT_GAZZETTA_URL =
            "https://www.gazzetta.it/calcio/prob_form/"
        const val DEFAULT_FANTACALCIO_URL =
            "https://www.fantacalcio.it/probabili-formazioni-serie-a"
        const val DEFAULT_FANTAMENNE_URL =
            "http://fantamenne.altervista.org/rv.htm?Sq=7&Quot=1&Invia=++Vai++"
    }

    suspend fun caricaDati(pesi: PesiFonti): StatoDati = withContext(Dispatchers.IO) {
        try {
            val rosaJsonRaw = scaricaTesto(rosaUrl)
            val probabiliJsonRaw = runCatching { scaricaTesto(probabiliUrl) }.getOrNull()
            val giornataJsonRaw = runCatching { scaricaTesto(giornataUrl) }.getOrNull()

            val giocatoriBase = parseRosaJson(rosaJsonRaw)
            val probabiliMap = probabiliJsonRaw?.let { parseProbabiliJson(it) }.orEmpty()
            val giornataMap = giornataJsonRaw?.let { parseGiornataJson(it) }.orEmpty()

            val gazzettaTesto = runCatching { pulisciHtml(scaricaTesto(gazzettaUrl)) }.getOrDefault("")
            val fantacalcioTesto = runCatching { pulisciHtml(scaricaTesto(fantacalcioUrl)) }.getOrDefault("")
            val fantamenneTesto = runCatching { pulisciHtml(scaricaTesto(fantamenneUrl)) }.getOrDefault("")

            val giocatoriArricchiti = giocatoriBase.map { giocatore ->
                val chiaveNome = LineupEngine.normalizzaTesto(giocatore.nome)
                val fontiCombinate = giocatore.fonti.toMutableMap()

                probabiliMap[chiaveNome]?.let { extraFonti ->
                    fontiCombinate.putAll(extraFonti)
                }

                estraiDettaglioDaTesto(giocatore.nome, gazzettaTesto, baseValore = 70.0)?.let {
                    fontiCombinate["gazzetta"] = it
                }
                estraiDettaglioDaTesto(giocatore.nome, fantacalcioTesto, baseValore = 68.0)?.let {
                    fontiCombinate["fantacalcio"] = it
                }
                estraiDettaglioFantamenne(giocatore.nome, fantamenneTesto)?.let {
                    fontiCombinate["fantamenne"] = it
                }

                // Override settimanale da data/giornata.json (infortunati, squalificati, media voto, prob)
                giornataMap[chiaveNome]?.let { overrideSettimanale ->
                    fontiCombinate["settimana"] = overrideSettimanale
                }

                giocatore.copy(fonti = fontiCombinate)
            }

            val risultati = LineupEngine.elaboraLista(giocatoriArricchiti, pesi)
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
                errore = "Errore caricamento dati: ${e.localizedMessage ?: "connessione non disponibile"}"
            )
        }
    }

    private fun scaricaTesto(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("User-Agent", "Mozilla/5.0 (Android) WinningElevenApp/1.0")
        }
        return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    private fun pulisciHtml(html: String): String {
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
            val fonti = mutableMapOf<String, DettaglioFonte>()

            val mvBase = if (item.has("media_voto")) item.optDouble("media_voto", -1.0)
            else if (item.has("mv")) item.optDouble("mv", -1.0)
            else -1.0

            val statoBase = item.optString("stato").ifBlank { item.optString("status") }
            val probBase = if (item.has("probabilita")) item.optDouble("probabilita", -1.0) else -1.0

            if (mvBase > 0.0 || probBase >= 0.0 || statoBase.isNotBlank()) {
                val probCalcolata = when {
                    probBase >= 0.0 -> probBase
                    mvBase > 0.0 -> ((mvBase - 5.0) * 35.0).coerceIn(10.0, 95.0)
                    else -> 60.0
                }
                val statoConMv = if (mvBase > 0.0) {
                    val mvFmt = String.format(Locale.ITALIAN, "%.2f", mvBase)
                    if (statoBase.isNotBlank()) "$statoBase · MV $mvFmt" else "MV $mvFmt"
                } else {
                    statoBase
                }
                fonti["base"] = DettaglioFonte(valore = probCalcolata, stato = statoConMv)
            }

            lista.add(Giocatore(nome = nome, squadra = squadra, ruolo = ruolo, fonti = fonti))
        }
        return lista
    }

    private fun parseProbabiliJson(raw: String): Map<String, Map<String, DettaglioFonte>> {
        val map = mutableMapOf<String, MutableMap<String, DettaglioFonte>>()
        val trimmed = raw.trim()
        val array = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val obj = JSONObject(trimmed)
                obj.optJSONArray("probabili")
                    ?: obj.optJSONArray("giocatori")
                    ?: JSONArray()
            }
            else -> JSONArray()
        }

        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val nome = obj.optString("nome").ifBlank { obj.optString("name") }.trim()
            if (nome.isBlank()) continue
            val chiaveNome = LineupEngine.normalizzaTesto(nome)
            val entryMap = map.getOrPut(chiaveNome) { mutableMapOf() }

            val fonte = obj.optString("fonte").ifBlank { "web" }
            val prob = obj.optDouble("probabilita", obj.optDouble("valore", 65.0))
            val stato = obj.optString("stato", "")
            entryMap[fonte] = DettaglioFonte(valore = prob, stato = stato)
        }
        return map
    }

    private fun parseGiornataJson(raw: String): Map<String, DettaglioFonte> {
        val map = mutableMapOf<String, DettaglioFonte>()
        val trimmed = raw.trim()
        val array = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val obj = JSONObject(trimmed)
                obj.optJSONArray("giocatori")
                    ?: obj.optJSONArray("indisponibili")
                    ?: obj.optJSONArray("rosa")
                    ?: JSONArray()
            }
            else -> JSONArray()
        }

        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val nome = obj.optString("nome").ifBlank { obj.optString("name") }.trim()
            if (nome.isBlank()) continue
            val chiave = LineupEngine.normalizzaTesto(nome)

            val statoGrezz = obj.optString("stato").ifBlank { obj.optString("condizione") }
            val mv = if (obj.has("media_voto")) obj.optDouble("media_voto", -1.0)
            else if (obj.has("mv")) obj.optDouble("mv", -1.0)
            else -1.0

            val prob = if (obj.has("probabilita")) {
                obj.optDouble("probabilita", 60.0)
            } else if (mv > 0.0) {
                ((mv - 5.0) * 35.0).coerceIn(10.0, 95.0)
            } else {
                60.0
            }

            val statoFormattato = buildString {
                if (statoGrezz.isNotBlank()) append(statoGrezz)
                if (mv > 0.0) {
                    if (isNotEmpty()) append(" · ")
                    append("MV ${String.format(Locale.ITALIAN, "%.2f", mv)}")
                }
            }

            val probFinale = if (
                statoGrezz.lowercase(Locale.ITALIAN).contains("squal") ||
                statoGrezz.lowercase(Locale.ITALIAN).contains("inf")
            ) {
                0.0
            } else {
                prob
            }

            map[chiave] = DettaglioFonte(valore = probFinale, stato = statoFormattato)
        }
        return map
    }

    private fun estraiDettaglioDaTesto(
        nomeGiocatore: String,
        testoPulito: String,
        baseValore: Double
    ): DettaglioFonte? {
        if (testoPulito.length < 60) return null
        val nomeNorm = LineupEngine.normalizzaTesto(nomeGiocatore)
        val cognome = nomeNorm.split(" ").lastOrNull { it.length >= 4 }.orEmpty()
        val idx = when {
            nomeNorm.isNotBlank() && testoPulito.contains(nomeNorm) -> testoPulito.indexOf(nomeNorm)
            cognome.isNotBlank() && testoPulito.contains(" $cognome ") -> testoPulito.indexOf(" $cognome ")
            else -> -1
        }
        if (idx < 0) return null

        val finestra = testoPulito.substring(
            maxOf(0, idx - 30),
            minOf(testoPulito.length, idx + 80)
        )
        val stato = when {
            finestra.contains("squal") -> "Squalificato"
            finestra.contains("inf") || finestra.contains("lesion") || finestra.contains("ko") -> "Infortunato"
            finestra.contains("ballott") -> "Ballottaggio"
            finestra.contains("panch") -> "Panchina"
            else -> "Titolare"
        }
        val valore = when (stato) {
            "Squalificato", "Infortunato" -> 0.0
            "Panchina" -> 25.0
            "Ballottaggio" -> 55.0
            else -> baseValore
        }
        return DettaglioFonte(valore = valore, stato = stato)
    }

    private fun estraiDettaglioFantamenne(
        nomeGiocatore: String,
        testoFantamenne: String
    ): DettaglioFonte? {
        if (testoFantamenne.length < 30) return null

        val testoNorm = LineupEngine.normalizzaTesto(testoFantamenne)
        val partiNome = LineupEngine.normalizzaTesto(nomeGiocatore)
            .split(" ")
            .filter { it.length >= 3 }

        if (partiNome.isEmpty()) return null

        val idx = partiNome.firstNotNullOfOrNull { parte ->
            val pos = testoNorm.indexOf(parte)
            if (pos >= 0) pos else null
        } ?: return null

        val finestra = testoNorm.substring(
            maxOf(0, idx - 25),
            minOf(testoNorm.length, idx + 140)
        )

        val statoDisciplinare = when {
            finestra.contains("squal") -> "Squalificato"
            finestra.contains("inf") || finestra.contains("lesion") || finestra.contains("ko") -> "Infortunato"
            else -> ""
        }

        val voto = Regex("\\b([4-9])\\s*[.,]?\\s*(\\d{1,2})\\b")
            .findAll(finestra)
            .mapNotNull { match ->
                val intero = match.groupValues[1].toIntOrNull() ?: return@mapNotNull null
                val dec = match.groupValues[2]
                "$intero.$dec".toDoubleOrNull()?.takeIf { it in 4.0..10.0 }
            }
            .firstOrNull()

        return if (voto != null) {
            val probDaVoto = if (statoDisciplinare.isNotBlank()) {
                0.0
            } else {
                ((voto - 5.0) * 35.0).coerceIn(10.0, 95.0)
            }
            val mvTesto = "MV ${String.format(Locale.ITALIAN, "%.2f", voto)}"
            val statoFinale = if (statoDisciplinare.isNotBlank()) {
                "$statoDisciplinare · $mvTesto"
            } else {
                mvTesto
            }
            DettaglioFonte(valore = probDaVoto, stato = statoFinale)
        } else if (statoDisciplinare.isNotBlank()) {
            DettaglioFonte(valore = 0.0, stato = statoDisciplinare)
        } else {
            null
        }
    }
}
