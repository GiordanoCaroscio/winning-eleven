package com.winningeleven.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt

private val WinningElevenColors = lightColorScheme(
    primary = Color(0xFF145A32),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4EFDF),
    onPrimaryContainer = Color(0xFF0B3B20),
    secondary = Color(0xFFB7950B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCF3CF),
    onSecondaryContainer = Color(0xFF4A3B00),
    background = Color(0xFFF6F8F7),
    surface = Color.White
)

@Composable
fun WinningElevenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WinningElevenColors,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WinningElevenScreen(
    risultati: List<RisultatoSquadra>,
    pesi: PesiFonti,
    ultimoAggiornamento: String,
    isLoading: Boolean,
    erroreMessaggio: String?,
    onAggiornaPesi: (PesiFonti) -> Unit,
    onRicaricaDati: () -> Unit
) {
    var tabSelezionata by remember { mutableIntStateOf(0) }
    var soloTopUndici by remember { mutableStateOf(false) }
    var filtroRicerca by remember { mutableStateOf("") }
    var giocatoreSelezionato by remember { mutableStateOf<RisultatoSquadra?>(null) }
    var menuAperto by remember { mutableStateOf(false) }
    var mostraInfoApp by remember { mutableStateOf(false) }

    val listaFiltrata = remember(risultati, soloTopUndici, filtroRicerca) {
        val base = if (soloTopUndici) {
            LineupEngine.estraiTopUndici(risultati, 11)
        } else {
            risultati
        }
        val query = LineupEngine.normalizzaTesto(filtroRicerca)
        if (query.isBlank()) {
            base
        } else {
            base.filter { item ->
                LineupEngine.normalizzaTesto(item.giocatore.nome).contains(query) ||
                    LineupEngine.normalizzaTesto(item.giocatore.squadra).contains(query)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Winning Eleven",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (ultimoAggiornamento.isNotBlank()) {
                            Text(
                                text = "Aggiornato: $ultimoAggiornamento",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onRicaricaDati, enabled = !isLoading) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Ricarica dati"
                        )
                    }
                    Box {
                        IconButton(onClick = { menuAperto = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Altre opzioni"
                            )
                        }
                        DropdownMenu(
                            expanded = menuAperto,
                            onDismissRequest = { menuAperto = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Info e versione") },
                                onClick = {
                                    menuAperto = false
                                    mostraInfoApp = true
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tabSelezionata == 0,
                    onClick = { tabSelezionata = 0 },
                    icon = { Icon(Icons.Default.SportsSoccer, contentDescription = null) },
                    label = { Text("Rosa & Top 11") }
                )
                NavigationBarItem(
                    selected = tabSelezionata == 1,
                    onClick = { tabSelezionata = 1 },
                    icon = { Icon(Icons.Default.Tune, contentDescription = null) },
                    label = { Text("Pesi Fonti") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                isLoading && risultati.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Caricamento rosa e probabili formazioni...")
                    }
                }

                tabSelezionata == 0 -> {
                    SchermataRosa(
                        risultati = listaFiltrata,
                        totaleRosa = risultati.size,
                        soloTopUndici = soloTopUndici,
                        onToggleTopUndici = { soloTopUndici = it },
                        filtroRicerca = filtroRicerca,
                        onFiltroChange = { filtroRicerca = it },
                        erroreMessaggio = erroreMessaggio,
                        onRicarica = onRicaricaDati,
                        onSelezionaGiocatore = { giocatoreSelezionato = it }
                    )
                }

                else -> {
                    SchermataPesiFonti(
                        pesi = pesi,
                        onPesiChange = onAggiornaPesi
                    )
                }
            }
        }
    }

    giocatoreSelezionato?.let { item ->
        DialogDettaglioFonti(
            item = item,
            onDismiss = { giocatoreSelezionato = null }
        )
    }

    if (mostraInfoApp) {
        DialogInfoApp(onDismiss = { mostraInfoApp = false })
    }
}

@Composable
private fun DialogInfoApp(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Winning Eleven") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Autore: Giordano Caroscio",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Versione: 1.0.0",
                    style = MaterialTheme.typography.bodyMedium
                )
                HorizontalDivider()
                Text(
                    text = "Calcola la probabilità di titolarità della rosa aggregando i dati di sei testate calcistiche e applicando pesi personalizzabili per ciascuna fonte.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Chiudi")
            }
        }
    )
}

@Composable
private fun SchermataRosa(
    risultati: List<RisultatoSquadra>,
    totaleRosa: Int,
    soloTopUndici: Boolean,
    onToggleTopUndici: (Boolean) -> Unit,
    filtroRicerca: String,
    onFiltroChange: (String) -> Unit,
    erroreMessaggio: String?,
    onRicarica: () -> Unit,
    onSelezionaGiocatore: (RisultatoSquadra) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (erroreMessaggio != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = erroreMessaggio,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = onRicarica) {
                            Text("Riprova")
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = filtroRicerca,
                onValueChange = onFiltroChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Cerca giocatore o squadra") }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !soloTopUndici,
                    onClick = { onToggleTopUndici(false) },
                    label = { Text("Tutta la rosa ($totaleRosa)") }
                )
                FilterChip(
                    selected = soloTopUndici,
                    onClick = { onToggleTopUndici(true) },
                    label = { Text("Top 11") }
                )
            }
        }

        itemsIndexed(
            items = risultati,
            key = { index, item -> "${item.giocatore.squadra}_${item.giocatore.nome}_$index" }
        ) { idx, item ->
            CardGiocatore(
                posizione = idx + 1,
                item = item,
                onClick = { onSelezionaGiocatore(item) }
            )
        }
    }
}

@Composable
private fun CardGiocatore(
    posizione: Int,
    item: RisultatoSquadra,
    onClick: () -> Unit
) {
    val probFormattata = String.format(Locale.ITALIAN, "%.1f%%", item.probPesata)

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "#$posizione · ${item.giocatore.nome}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.giocatore.squadra} (${item.giocatore.ruolo}) · ${item.statoSintetico}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Titolari su ${item.fontiTitolari}/${item.fontiDisponibili} fonti attive",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = probFormattata,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun SchermataPesiFonti(
    pesi: PesiFonti,
    onPesiChange: (PesiFonti) -> Unit
) {
    val vociFonti = listOf(
        Triple("gazzetta", "Gazzetta dello Sport", pesi.gazzetta),
        Triple("fantacalcio", "Fantacalcio", pesi.fantacalcio),
        Triple("sos_fanta", "SOS Fanta", pesi.sosFanta),
        Triple("fanta_piu_3", "Fanta Più 3", pesi.fantaPiu3),
        Triple("sky_sport", "Sky Sport", pesi.skySport),
        Triple("tutto_il_calcio", "Tutto il Calcio", pesi.tuttoIlCalcio)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Peso di ciascuna fonte (0.0 - 2.0)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(onClick = { onPesiChange(PesiFonti()) }) {
                    Text("Reset 1.0")
                }
            }
        }

        itemsIndexed(vociFonti) { _, (chiave, etichetta, valoreAttuale) ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = etichetta, fontWeight = FontWeight.Medium)
                        Text(
                            text = String.format(Locale.ITALIAN, "%.1f", valoreAttuale),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = valoreAttuale.toFloat(),
                        onValueChange = { nuovo ->
                            val arrotondato = (nuovo * 10f).roundToInt() / 10.0
                            val aggiornati = when (chiave) {
                                "gazzetta" -> pesi.copy(gazzetta = arrotondato)
                                "fantacalcio" -> pesi.copy(fantacalcio = arrotondato)
                                "sos_fanta" -> pesi.copy(sosFanta = arrotondato)
                                "fanta_piu_3" -> pesi.copy(fantaPiu3 = arrotondato)
                                "sky_sport" -> pesi.copy(skySport = arrotondato)
                                "tutto_il_calcio" -> pesi.copy(tuttoIlCalcio = arrotondato)
                                else -> pesi
                            }
                            onPesiChange(aggiornati)
                        },
                        valueRange = 0f..2f
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogDettaglioFonti(
    item: RisultatoSquadra,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${item.giocatore.nome} (${item.giocatore.squadra})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Probabilità pesata: ${String.format(Locale.ITALIAN, "%.1f%%", item.probPesata)}",
                    fontWeight = FontWeight.Bold
                )
                Text(text = "Stato: ${item.statoSintetico}")
                HorizontalDivider()
                if (item.giocatore.fonti.isEmpty()) {
                    Text("Nessun dettaglio disponibile dalle fonti per questo giocatore.")
                } else {
                    item.giocatore.fonti.forEach { (fonte, dett) ->
                        val statoInfo = if (dett.stato.isNotBlank()) " · ${dett.stato}" else ""
                        Text(
                            text = "• $fonte: ${String.format(Locale.ITALIAN, "%.1f%%", dett.valore)}$statoInfo",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Chiudi")
            }
        }
    )
}
