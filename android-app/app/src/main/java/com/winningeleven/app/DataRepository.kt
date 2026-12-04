package com.winningeleven.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.FileNotFoundException
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DataRepository(
    private val rosaUrl: String = DEFAULT_ROSA_URL,
    private val probabiliUrl: String = DEFAULT_PROBABILI_URL,
    private val gazzettaUrl: String = DEFAULT_GAZZETTA_URL,
    private val fantacalcioUrl: String = DEFAULT_FANTACALCIO_URL
) {

    data class DatiCaricati(
        val rosa: List<GiocatoreRosa>,
        val probabili: List<GiocatoreProbabile>,
        val ultimoAggiornamento: String = ""
    )

    suspend fun caricaDati(): Result<DatiCaricati> = withContext(Dispatchers.IO) {
        runCatching {
            val oraAdesso = SimpleDateFormat("dd/MM HH:mm", Locale.ITALIAN).format(Date())

            val rosaRaw = scaricaConFallbackRamo(rosaUrl)
            val rosa = parseRosaJson(rosaRaw)

            val baseProbabili = try {
                val probRaw = scaricaConFallbackRamo(probabiliUrl)
                parseProbabiliJson(probRaw).first
            } catch (_: Exception) {
                emptyList()
            }

            val probabiliLive = aggiornaDaFontiLive(rosa, baseProbabili)

            DatiCaricati(
                rosa = rosa,
                probabili = probabiliLive,
                ultimoAggiornamento = oraAdesso
            )
        }
    }

    private fun aggiornaDaFontiLive(
        rosa: List<GiocatoreRosa>,
        baseProbabili: List<GiocatoreProbabile>
    ): List<GiocatoreProbabile> {
        val testoGazzetta = scaricaTestoNormalizzato(gazzettaUrl)
        val testoFantacalcio = scaricaTestoNormalizzato(fantacalcioUrl)

        val gazzettaValida = testoGazzetta.length > 200
        val fantacalcioValida = testoFantacalcio.length > 200

        val mappaBase = baseProbabili.associateBy {
            "${LineupEngine.normalizzaSquadra(it.squadra)}_${LineupEngine.normalizzaTesto(it.nome)}"
        }

        return rosa.map { membro ->
            val chiave = "${LineupEngine.normalizzaSquadra(membro.squadra)}_${LineupEngine.normalizzaTesto(membro.nome)}"
            val esistente = mappaBase[chiave]
            val fontiAggiornate = esistente?.fonti?.toMutableMap() ?: mutableMapOf()

            // 1. Analisi Gazzetta dello Sport
            if (gazzettaValida) {
                val dettGazzetta = analizzaGiocatoreNelTesto(
                    nomeGiocatore = membro.nome,
                    testoNormalizzato = testoGazzetta,
                    etichettaTitolare = "Titolare (Gazzetta)",
                    cercaPercentuale = false
                )
                fontiAggiornate["gazzetta"] = dettGazzetta
            } else if (!fontiAggiornate.containsKey("gazzetta")) {
                fontiAggiornate["gazzetta"] = DettaglioFonte(0.0, "Fonte non raggiungibile")
            }

            // 2. Analisi Fantacalcio.it
            if (fantacalcioValida) {
                val dettFantacalcio = analizzaGiocatoreNelTesto(
                    nomeGiocatore = membro.nome,
                    testoNormalizzato = testoFantacalcio,
                    etichettaTitolare = "Titolare (Fantacalcio)",
                    cercaPercentuale = true
                )
                fontiAggiornate["fantacalcio"] = dettFantacalcio
            } else if (!fontiAggiornate.containsKey("fantacalcio")) {
                fontiAggiornate["fantacalcio"] = DettaglioFonte(0.0, "Fonte non raggiungibile")
            }

            val valoriAttivi = fontiAggiornate.values.filter { it.valore > 0.0 }
            val media = if (valoriAttivi.isNotEmpty()) {
                kotlin.math.round(valoriAttivi.map { it.valore }.average() * 10.0) / 10.0
            } else {
                0.0
            }
            val titolari = fontiAggiornate.values.count { it.valore >= 60.0 }

            GiocatoreProbabile(
                nome = membro.nome,
                squadra = membro.squadra.ifBlank { esistente?.squadra ?: "" },
                ruolo = membro.ruolo.ifBlank { esistente?.ruolo ?: "C" },
                probMedia = media,
                fontiAttive = fontiAggiornate.size,
                fontiTitolari = titolari,
                fonti = fontiAggiornate
            )
        }
    }

    private fun analizzaGiocatoreNelTesto(
        nomeGiocatore: String,
        testoNormalizzato: String,
        etichettaTitolare: String,
        cercaPercentuale: Boolean
    ): DettaglioFonte {
        val nomeNorm = LineupEngine.normalizzaTesto(nomeGiocatore)
        val partiNome = nomeNorm.split(" ").filter { it.length >= 3 }
        val cognome = partiNome.firstOrNull().orEmpty()

        val indiceMatch = when {
            nomeNorm.isNotBlank() && testoNormalizzato.contains(nomeNorm) ->
                testoNormalizzato.indexOf(nomeNorm)
            cognome.length >= 4 && testoNormalizzato.contains(" $cognome ") ->
                testoNormalizzato.indexOf(" $cognome ")
            else -> -1
        }

        if (indiceMatch < 0) {
            return DettaglioFonte(valore = 0.0, stato = "Non in pagina")
        }

        val inizioFinestra = maxOf(0, indiceMatch - 100)
        val fineFinestra = minOf(testoNormalizzato.length, indiceMatch + 150)
        val contesto = testoNormalizzato.substring(inizioFinestra, fineFinestra)

        if (cercaPercentuale) {
            val intornoStretto = testoNormalizzato.substring(
                maxOf(0, indiceMatch - 25),
                minOf(testoNormalizzato.length, indiceMatch + 45)
            )
            val matchPerc = Regex("\\b(100|[1-9]?[0-9])\\s*%").find(intornoStretto)
            val perc = matchPerc?.groupValues?.getOrNull(1)?.toDoubleOrNull()
            if (perc != null && perc in 1.0..100.0) {
                val statoPerc = when {
                    perc >= 75.0 -> "Titolare ($perc%)"
                    perc >= 45.0 -> "Ballottaggio ($perc%)"
                    else -> "Panchina ($perc%)"
                }
                return DettaglioFonte(valore = perc, stato = statoPerc)
            }
        }

        val (valoreStimato, etichettaStato) = when {
            contesto.contains("squalificat") ||
                contesto.contains("infortun") ||
                contesto.contains("indisponibil") ||
                contesto.contains("assent") -> 0.0 to "Assente / Stop"
            contesto.contains("dubbio") ||
                contesto.contains("ballottaggio") -> 50.0 to "In dubbio"
            contesto.contains("panchina") ||
                contesto.contains("riserv") -> 25.0 to "Panchina"
            else -> 75.0 to etichettaTitolare
        }

        return DettaglioFonte(valore = valoreStimato, stato = etichettaStato)
    }

    private fun scaricaTestoNormalizzato(urlString: String): String {
        return try {
            val html = scaricaTesto(urlString)
            LineupEngine.normalizzaTesto(pulisciHtml(html))
        } catch (_: Exception) {
            ""
        }
    }

    private fun pulisciHtml(html: String): String {
        val senzaScriptStyle = html
            .replace(Regex("(?is)<script[^>]*>.*?</script>"), " ")
            .replace(Regex("(?is)<style[^>]*>.*?</style>"), " ")
        val senzaTag = senzaScriptStyle.replace(Regex("<[^>]+>"), " ")
        return senzaTag
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun scaricaConFallbackRamo(urlString: String): String {
        return try {
            scaricaTesto(urlString)
        } catch (e: FileNotFoundException) {
            val urlAlternativo = when {
                urlString.contains("/main/") -> urlString.replace("/main/", "/master/")
                urlString.contains("/master/") -> urlString.replace("/master/", "/main/")
                else -> throw e
            }
            scaricaTesto(urlAlternativo)
        }
    }

    private fun scaricaTesto(urlString: String): String {
        val separatore = if (urlString.contains("?")) "&" else "?"
        val urlSenzaCache = "$urlString${separatore}t=${System.currentTimeMillis()}"

        val connection = (URL(urlSenzaCache).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 15_000
            useCaches = false
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
            )
            setRequestProperty("Accept", "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8")
            setRequestProperty("Accept-Language", "it-IT,it;q=0.9")
        }

        try {
            val codice = connection.responseCode
            if (codice == HttpURLConnection.HTTP_NOT_FOUND) {
                throw FileNotFoundException("File non trovato (HTTP 404): $urlString")
            }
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
            if (nome.isBlank()) continue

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
            if (nome.isBlank()) continue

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
        const val DEFAULT_ROSA_URL =
            "https://raw.githubusercontent.com/GiordanoCaroscio/winning-eleven/main/data/rosa.json"
        const val DEFAULT_PROBABILI_URL =
            "https://raw.githubusercontent.com/GiordanoCaroscio/winning-eleven/main/data/probabili.json"
        const val DEFAULT_GAZZETTA_URL =
            "https://www.gazzetta.it/calcio/prob_form/"
        const val DEFAULT_FANTACALCIO_URL =
            "https://www.fantacalcio.it/probabili-formazioni-serie-a"
    }
}
