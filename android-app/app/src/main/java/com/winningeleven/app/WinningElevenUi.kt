package com.winningeleven.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.roundToInt

private val OroWinning = Color(0xFFF4D03F)
private val VerdeScuroCampo = Color(0xFF145A32)
private val VerdeChiaroCampo = Color(0xFF196F3D)
private val BiancoLinee = Color.White.copy(alpha = 0.22f)
private val CartaSemitrasparente = Color(0xFF0D3B21).copy(alpha = 0.84f)

private val WinningElevenColors = lightColorScheme(
    primary = Color(0xFF1E8449),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF234E34),
    onPrimaryContainer = OroWinning,
    secondary = OroWinning,
    onSecondary = Color(0xFF1B2631),
    secondaryContainer = Color(0xFFFCF3CF),
    onSecondaryContainer = Color(0xFF4A3B00),
    background = VerdeScuroCampo,
    surface = CartaSemitrasparente,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFD5E8DC)
)

@Composable
fun WinningElevenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WinningElevenColors,
        content = content
    )
}

@Composable
private fun SfondoCampoCalcioVerticale(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VerdeScuroCampo)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Bande erbose orizzontali
            val strisce = 6
            val altezzaStriscia = h / strisce
            for (i in 0 until strisce) {
                if (i % 2 == 1) {
                    drawRect(
                        color = VerdeChiaroCampo.copy(alpha = 0.75f),
                        topLeft = Offset(0f, i * altezzaStriscia),
                        size = Size(w, altezzaStriscia)
                    )
                }
            }

            // Bordo campo verticale
            val margineX = w * 0.08f
            val margineY = h * 0.05f
            val campoW = w - (margineX * 2f)
            val campoH = h - (margineY * 2f)
            val stroke = Stroke(width = 3.5f)

            drawRect(
                color = BiancoLinee,
                topLeft = Offset(margineX, margineY),
                size = Size(campoW, campoH),
                style = stroke
            )

            // Linea di centrocampo
            val centroY = h * 0.5f
            drawLine(
                color = BiancoLinee,
                start = Offset(margineX, centroY),
                end = Offset(w - margineX, centroY),
                strokeWidth = 3.5f
            )

            // Cerchio di centrocampo
            val raggioCerchio = minOf(campoW, campoH) * 0.16f
            drawCircle(
                color = BiancoLinee,
                radius = raggioCerchio,
                center = Offset(w * 0.5f, centroY),
                style = stroke
            )

            // Area di rigore superiore e inferiore
            val areaW = campoW * 0.52f
            val areaH = campoH * 0.14f
            val areaLeft = (w - areaW) * 0.5f
            drawRect(
                color = BiancoLinee,
                topLeft = Offset(areaLeft, margineY),
                size = Size(areaW, areaH),
                style = stroke
            )
            drawRect(
                color = BiancoLinee,
                topLeft = Offset(areaLeft, margineY + campoH - areaH),
                size = Size(areaW, areaH),
                style = stroke
            )
        }

        // Scritta centrale dell'app in giallo oro
        Text(
            text = "WINNING ELEVEN",
            color = OroWinning.copy(alpha = 0.24f),
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            letterSpacing = 3.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
        )
    }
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
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0B3B20).copy(alpha = 0.92f),
                    titleContentColor = OroWinning,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Column {
                        Text(
                            text = "Winning Eleven",
                            fontFamily = FontFamily.Serif,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = OroWinning
                        )
                        if (ultimoAggiornamento.isNotBlank()) {
                            Text(
                                text = "Aggiornato: $ultimoAggiornamento",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD5E8DC),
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
                    // Apre direttamente il popup info
                    IconButton(onClick = { mostraInfoApp = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Info app"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0B3B20).copy(alpha = 0.95f)
            ) {
                NavigationBarItem(
                    selected = tabSelezionata == 0,
                    onClick = { tabSelezionata = 0 },
                    icon = { Icon(Icons.Default.SportsSoccer, contentDescription = null) },
                    label = { Text("Formazione", fontSize = 12.sp) }
                )
                NavigationBarItem(
                    selected = tabSelezionata == 1,
                    onClick = { tabSelezionata = 1 },
                    icon = { Icon(Icons.Default.Tune, contentDescription = null) },
                    label = { Text("Pesi Fonti", fontSize = 12.sp) }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            SfondoCampoCalcioVerticale()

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
                            CircularProgressIndicator(color = OroWinning)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Caricamento rosa e probabili formazioni...",
                                color = Color.White,
                                fontSize = 13.sp
                            )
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
        containerColor = Color(0xFF0E4225),
        titleContentColor = OroWinning,
        textContentColor = Color.White,
        title = {
            Text(
                text = "Winning Eleven",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Autore: Giordano Caroscio",
                    fontWeight = FontWeight.SemiBold,
                    color = OroWinning,
                    fontSize = 14.sp
                )
                Text(
                    text = "Versione: 1.0.0",
                    fontSize = 13.sp
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                Text(
                    text = "Calcola la probabilità di titolarità per la rosa aggregando sei testate calcistiche e applicando pesi personalizzabili alle fonti.",
                    fontSize = 13.sp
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
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = erroreMessaggio,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 12.sp,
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
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                label = { Text("Cerca giocatore o squadra", fontSize = 12.sp) }
            )
        }

        // Riga separata: Rosa a sinistra, Top 11 al centro
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    FilterChip(
                        selected = !soloTopUndici,
                        onClick = { onToggleTopUndici(false) },
                        label = {
                            Text(
                                text = "Rosa ($totaleRosa)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    )
                }

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    FilterChip(
                        selected = soloTopUndici,
                        onClick = { onToggleTopUndici(true) },
                        label = {
                            Text(
                                text = "Top 11",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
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
        colors = CardDefaults.cardColors(containerColor = CartaSemitrasparente)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "#$posizione · ${item.giocatore.nome}",
                    fontFamily = FontFamily.Serif,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = "${item.giocatore.squadra} (${item.giocatore.ruolo}) · ${item.statoSintetico}",
                    fontSize = 11.sp,
                    color = Color(0xFFD5E8DC),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Titolari: ${item.fontiTitolari}/${item.fontiDisponibili} fonti",
                    fontSize = 11.sp,
                    color = OroWinning.copy(alpha = 0.9f)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                color = OroWinning.copy(alpha = 0.18f),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = probFormattata,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = OroWinning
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
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Peso fonti (0.0 - 2.0)",
                    fontFamily = FontFamily.Serif,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = OroWinning
                )
                OutlinedButton(onClick = { onPesiChange(PesiFonti()) }) {
                    Text("Reset 1.0", fontSize = 12.sp, color = Color.White)
                }
            }
        }

        itemsIndexed(vociFonti) { _, (chiave, etichetta, valoreAttuale) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CartaSemitrasparente)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = etichetta, fontSize = 13.sp, color = Color.White)
                        Text(
                            text = String.format(Locale.ITALIAN, "%.1f", valoreAttuale),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = OroWinning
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
        containerColor = Color(0xFF0E4225),
        titleContentColor = OroWinning,
        textContentColor = Color.White,
        title = {
            Text(
                text = "${item.giocatore.nome} (${item.giocatore.squadra})",
                fontFamily = FontFamily.Serif,
                fontSize = 16.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Probabilità pesata: ${String.format(Locale.ITALIAN, "%.1f%%", item.probPesata)}",
                    fontWeight = FontWeight.Bold,
                    color = OroWinning,
                    fontSize = 14.sp
                )
                Text(text = "Stato: ${item.statoSintetico}", fontSize = 13.sp)
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                if (item.giocatore.fonti.isEmpty()) {
                    Text("Nessun dettaglio disponibile dalle fonti.", fontSize = 12.sp)
                } else {
                    item.giocatore.fonti.forEach { (fonte, dett) ->
                        val statoInfo = if (dett.stato.isNotBlank()) " · ${dett.stato}" else ""
                        Text(
                            text = "• $fonte: ${String.format(Locale.ITALIAN, "%.1f%%", dett.valore)}$statoInfo",
                            fontSize = 12.sp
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
