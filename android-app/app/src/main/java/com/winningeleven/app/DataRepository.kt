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

    suspend fun caricaDati(pesi: PesiFonti): StatoDati = withContext(Dispatchers.IO) {
        try {
            val rosaJsonRaw = scaricaTesto(rosaUrl)
            val probabiliJsonRaw = runCatching { scaricaTesto(probabiliUrl) }.getOrNull()

            val giocatoriBase = parseRosaJson(rosaJsonRaw)
            val probabiliMap = probabiliJsonRaw?.let { parseProbabiliJson(it) }.orEmpty()

            val gazzettaTesto = runCatching { pulisciHtml(scaricaTesto(gazzettaUrl)) }.getOrDefault("")
            val fantacalcioTesto = runCatching { pulisciHtml(scaricaTesto(fantacalcioUrl)) }.getOrDefault("")
            val fantamenneTesto = runCatching { pulisciHtml(scaricaTesto(fantamenneUrl)) }.getOrDefault("")

            val giocatoriArricchiti = giocatoriBase.map { giocatore ->
                val fontiCombinate = giocatore.fonti.toMutableMap()

                probabiliMap[LineupEngine.normalizzaTesto(giocatore.nome)]?.let { extraFonti ->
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

                giocatore.copy(fonti = fontiCombinate)
            }

            val risultati = LineupEngine.elaboraLista(giocatoriArricchiti, pesi)
            val ora = SimpleDateFormat("HH:mm:ss", Locale.ITALIAN).format(Date())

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

            item.optJSONObject("fonti")?.let { fontiObj ->
                val keys = fontiObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val v = fontiObj.opt(key)
                    if (v is JSONObject) {
                        fonti[key] = DettaglioFonte(
                            valore = v.optDouble("valore", 50.0),
                            stato = v.optString("stato", "")
                        )
                    } else if (v is Number) {
                        fonti[key] = DettaglioFonte(valore = v.toDouble(), stato = "")
                    }
                }
            }

            val statoDiretto = item.optString("stato").ifBlank { item.optString("status") }
            val probDiretta = if (item.has("probabilita")) item.optDouble("probabilita", -1.0) else -1.0
            if (probDiretta >= 0.0 || statoDiretto.isNotBlank()) {
                fonti["base"] = DettaglioFonte(
                    valore = if (probDiretta >= 0.0) probDiretta else 60.0,
                    stato = statoDiretto
                )
            }

            lista.add(
                Giocatore(
                    nome = nome,
                    squadra = squadra,
                    ruolo = ruolo,
                    fonti = fonti
                )
            )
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
        if (testoFantamenne.length < 60) return null
        val nomeNorm = LineupEngine.normalizzaTesto(nomeGiocatore)
        val cognome = nomeNorm.split(" ").firstOrNull { it.length >= 4 }.orEmpty()
        val idx = when {
            nomeNorm.isNotBlank() && testoFantamenne.contains(nomeNorm) -> testoFantamenne.indexOf(nomeNorm)
            cognome.isNotBlank() && testoFantamenne.contains(" $cognome ") -> testoFantamenne.indexOf(" $cognome ")
            else -> -1
        }
        if (idx < 0) return null

        val finestra = testoFantamenne.substring(
            maxOf(0, idx - 40),
            minOf(testoFantamenne.length, idx + 90)
        )
        val stato = when {
            finestra.contains("squal") -> "Squalificato"
            finestra.contains("inf") || finestra.contains("lesion") || finestra.contains("ko") -> "Infortunato"
            else -> ""
        }
        val matchVoto = Regex("\\b([4-9](?:[.,]\\d{1,2})|10(?:[.,]0)?)\\b").find(finestra)
        val voto = matchVoto?.groupValues?.getOrNull(1)?.replace(",", ".")?.toDoubleOrNull()

        return if (voto != null) {
            val probDaVoto = if (stato == "Squalificato" || stato == "Infortunato") {
                0.0
            } else {
                ((voto - 5.0) * 35.0).coerceIn(10.0, 95.0)
            }
            val etichettaStato = if (stato.isNotBlank()) {
                "$stato · MV ${String.format(Locale.ITALIAN, "%.2f", voto)}"
            } else {
                "MV ${String.format(Locale.ITALIAN, "%.2f", voto)}"
            }
            DettaglioFonte(valore = probDaVoto, stato = etichettaStato)
        } else if (stato.isNotBlank()) {
            DettaglioFonte(valore = 0.0, stato = stato)
        } else {
            null
        }
    }
}
