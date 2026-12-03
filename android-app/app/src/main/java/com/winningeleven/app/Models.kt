package com.winningeleven.app

data class GiocatoreRosa(
    val id: String = "",
    val nome: String,
    val squadra: String,
    val ruolo: String = "C",
    val prezzo: Int = 0
)

data class DettaglioFonte(
    val valore: Double = 0.0,
    val stato: String = ""
)

data class GiocatoreProbabile(
    val nome: String,
    val squadra: String,
    val ruolo: String = "C",
    val probMedia: Double = 0.0,
    val fontiAttive: Int = 0,
    val fontiTitolari: Int = 0,
    val fonti: Map<String, DettaglioFonte> = emptyMap()
)

data class RisultatoSquadra(
    val giocatore: GiocatoreProbabile,
    val nellaRosa: Boolean,
    val probPesata: Double,
    val fontiDisponibili: Int,
    val fontiTitolari: Int,
    val statoSintetico: String
)

data class PesiFonti(
    val gazzetta: Double = 1.0,
    val fantacalcio: Double = 1.0,
    val sosFanta: Double = 1.0,
    val fantaPiu3: Double = 1.0,
    val skySport: Double = 1.0,
    val tuttoIlCalcio: Double = 1.0
) {
    fun pesoPer(codiceFonte: String): Double = when (codiceFonte.lowercase()) {
        "gazzetta" -> gazzetta
        "fantacalcio" -> fantacalcio
        "sos_fanta", "sosfanta" -> sosFanta
        "fanta_piu_3", "fantapiu3" -> fantaPiu3
        "sky_sport", "skysport" -> skySport
        "tutto_il_calcio", "tuttoilcalcio" -> tuttoIlCalcio
        else -> 1.0
    }

    fun mappaCompleta(): Map<String, Double> = mapOf(
        "gazzetta" to gazzetta,
        "fantacalcio" to fantacalcio,
        "sos_fanta" to sosFanta,
        "fanta_piu_3" to fantaPiu3,
        "sky_sport" to skySport,
        "tutto_il_calcio" to tuttoIlCalcio
    )
}
