package com.winningeleven.app

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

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

class MainActivity : ComponentActivity() {

    private val repository = DataRepository()

    private var risultati by mutableStateOf<List<RisultatoSquadra>>(emptyList())
    private var giocatoriGreggi by mutableStateOf<List<Giocatore>>(emptyList())
    private var pesi by mutableStateOf(PesiFonti())
    private var ultimoAggiornamento by mutableStateOf("")
    private var isLoading by mutableStateOf(false)
    private var erroreMessaggio by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        setContent {
            WinningElevenTheme(temaScuro = true) {
                WinningElevenScreen(
                    risultati = risultati,
                    pesi = pesi,
                    ultimoAggiornamento = ultimoAggiornamento,
                    isLoading = isLoading,
                    erroreMessaggio = erroreMessaggio,
                    onAggiornaPesi = { nuoviPesi: PesiFonti ->
                        pesi = nuoviPesi
                        if (giocatoriGreggi.isNotEmpty()) {
                            risultati = LineupEngine.elaboraLista(giocatoriGreggi, nuoviPesi)
                        }
                    },
                    onRicaricaDati = { ricaricaDati() }
                )
            }
        }

        ricaricaDati()
    }

    private fun ricaricaDati() {
        if (isLoading) return
        lifecycleScope.launch {
            isLoading = true
            erroreMessaggio = null
            val stato = repository.caricaDati(pesi)
            if (stato.risultati.isNotEmpty()) {
                risultati = stato.risultati
                giocatoriGreggi = stato.risultati.map { it.giocatore }
                ultimoAggiornamento = stato.ultimoAggiornamento
                erroreMessaggio = stato.errore
            } else {
                erroreMessaggio = stato.errore ?: "Nessun dato disponibile."
            }
            isLoading = false
        }
    }
}
