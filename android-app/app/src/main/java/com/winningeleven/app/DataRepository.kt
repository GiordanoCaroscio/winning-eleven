package com.winningeleven.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class DataRepository(
    private val rosaUrl: String = DEFAULT_ROSA_URL,
    private val probabiliUrl: String = DEFAULT_PROBABILI_URL
) {

    data class DatiCaricati(
        val rosa: List<GiocatoreRosa>,
        val probabili: List<GiocatoreProbabile>,
        val ultimoAggiornamento: String = ""
    )

    suspend fun caricaDati(): Result<DatiCaricati> = withContext(Dispatchers.IO) {
        runCatching {
            val rosaRaw = scaricaTesto(rosaUrl)
            val probabiliRaw = scaricaTesto(probabiliUrl)

            val rosa = parseRosaJson(rosaRaw)
            val (probabili, updatedAt) = parseProbabiliJson(probabiliRaw)

            DatiCaricati(
                rosa = rosa,
                probabili = probabili,
                ultimoAggiornamento = updatedAt
            )
        }
    }

    private fun scaricaTesto(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("User-Agent", "WinningEleven-Android")
        }

        try {
            val codice = connection.responseCode
            if (codice !in 200..299) {
                error("Errore HTTP $codice durante il download da $urlString")
            }
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun parseRosaJson(jsonText: String): List<GiocatoreRosa> {
        val trimmed = jsonText.trim()
        val array = if (trimmed.startsWith("{")) {
            val obj = JSONObject(trimmed)
            obj.optJSONArray("giocatori")
                ?: obj.optJSONArray("rosa")
                ?: JSONArray()
        } else {
            JSONArray(trimmed)
        }

        val risultato = mutableListOf<GiocatoreRosa>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val nome = item.optString("nome").ifBlank { item.optString("name") }.trim()
            val squadra = item.optString("squadra").ifBlank { item.optString("team") }.trim()
            if (nome.isBlank() || squadra.isBlank()) continue

            risultato.add(
                GiocatoreRosa(
                    id = item.optString("id", i.toString()),
                    nome = nome,
                    squadra = squadra,
                    ruolo = item.optString("ruolo").ifBlank { item.optString("role", "C") }.trim(),
                    prezzo = item.optInt("prezzo", item.optInt("costo", 0))
                )
            )
        }
        return risultato
    }

    private fun parseProbabiliJson(jsonText: String): Pair<List<GiocatoreProbabile>, String> {
        val trimmed = jsonText.trim()
        val rootObj = if (trimmed.startsWith("{")) JSONObject(trimmed) else JSONObject()
        val updatedAt = rootObj.optString("updated_at", "")

        val array = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            rootObj.has("giocatori") -> rootObj.optJSONArray("giocatori") ?: JSONArray()
            rootObj.has("players") -> rootObj.optJSONArray("players") ?: JSONArray()
            else -> JSONArray()
        }

        val giocatori = mutableListOf<GiocatoreProbabile>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val nome = item.optString("nome").ifBlank { item.optString("name") }.trim()
            val squadra = item.optString("squadra").ifBlank { item.optString("team") }.trim()
            if (nome.isBlank() || squadra.isBlank()) continue

            val fontiMap = mutableMapOf<String, DettaglioFonte>()
            val fontiObj = item.optJSONObject("fonti")
            if (fontiObj != null) {
                val keys = fontiObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val entry = fontiObj.opt(key)
                    when (entry) {
                        is JSONObject -> {
                            val valNum = entry.optDouble("valore", entry.optDouble("prob", 0.0))
                            val statoStr = entry.optString("stato", "")
                            fontiMap[key] = DettaglioFonte(valore = valNum, stato = statoStr)
                        }
                        is Number -> {
                            fontiMap[key] = DettaglioFonte(valore = entry.toDouble(), stato = "")
                        }
                    }
                }
            }

            giocatori.add(
                GiocatoreProbabile(
                    nome = nome,
                    squadra = squadra,
                    ruolo = item.optString("ruolo").ifBlank { item.optString("role", "C") }.trim(),
                    probMedia = item.optDouble("prob_media", item.optDouble("probMedia", 0.0)),
                    fontiAttive = item.optInt("fonti_attive", item.optInt("fontiAttive", fontiMap.size)),
                    fontiTitolari = item.optInt("fonti_titolari", item.optInt("fontiTitolari", 0)),
                    fonti = fontiMap
                )
            )
        }

        return giocatori to updatedAt
    }

    companion object {
        // Sostituisci <tuo-utente> e <tuo-repo> con i valori del tuo repository GitHub
        const val DEFAULT_ROSA_URL =
            "https://raw.githubusercontent.com/<GiordanoCaroscio>/<winning-eleven>/main/data/rosa.json"
        const val DEFAULT_PROBABILI_URL =
            "https://raw.githubusercontent.com/<GiordanoCaroscio>/<winning-eleven>/main/data/probabili.json"
    }
}
