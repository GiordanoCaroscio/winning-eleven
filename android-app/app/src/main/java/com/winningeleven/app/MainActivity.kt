package com.winningeleven.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = DataRepository()

        setContent {
            WinningElevenTheme {
                val scope = rememberCoroutineScope()

                var rosa by remember { mutableStateOf<List<GiocatoreRosa>>(emptyList()) }
                var probabili by remember { mutableStateOf<List<GiocatoreProbabile>>(emptyList()) }
                var pesi by remember { mutableStateOf(PesiFonti()) }
                var ultimoAggiornamento by remember { mutableStateOf("") }
                var isLoading by remember { mutableStateOf(true) }
                var erroreMessaggio by remember { mutableStateOf<String?>(null) }

                fun carica() {
                    scope.launch {
                        isLoading = true
                        erroreMessaggio = null
                        val res = repository.caricaDati()
                        res.onSuccess { dati ->
                            rosa = dati.rosa
                            probabili = dati.probabili
                            ultimoAggiornamento = dati.ultimoAggiornamento
                        }.onFailure { err ->
                            erroreMessaggio = err.message ?: "Errore durante il caricamento dati"
                        }
                        isLoading = false
                    }
                }

                LaunchedEffect(Unit) {
                    carica()
                }

                val classifica = remember(rosa, probabili, pesi) {
                    LineupEngine.calcolaProbabilitaRosa(
                        rosa = rosa,
                        probabili = probabili,
                        pesi = pesi
                    )
                }

                WinningElevenScreen(
                    risultati = classifica,
                    pesi = pesi,
                    ultimoAggiornamento = ultimoAggiornamento,
                    isLoading = isLoading,
                    erroreMessaggio = erroreMessaggio,
                    onAggiornaPesi = { nuoviPesi -> pesi = nuoviPesi },
                    onRicaricaDati = { carica() }
                )
            }
        }
    }
}
