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
import androidx.compose.material.icons.filled.Groups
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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

private val SfondoVerdeLeggero = Color(0xFFEAF3EC)
private val FasciaCampoLeggera = Color(0xFFDCEBE0)
private val LineeCampoSobrie = Color(0xFF8EB89B).copy(alpha = 0.55f)
private val VerdeScuroTesto = Color(0xFF143D25)
private val VerdeMedioTesto = Color(0xFF3E634C)
private val OroSobrio = Color(0xFFC59B1B)
private val OroTestoLeggibile = Color(0xFF7D5D00)
private val SuperficieCardSobria = Color.White.copy(alpha = 0.90f)

private val WinningElevenColors = lightColorScheme(
    primary = Color(0xFF1E6B3B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6ECE0),
    onPrimaryContainer = VerdeScuroTesto,
    secondary = OroSobrio,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF6ECC8),
    onSecondaryContainer = OroTestoLeggibile,
    background = SfondoVerdeLeggero,
    surface = SuperficieCardSobria,
    onSurface = VerdeScuroTesto,
    onSurfaceVariant = VerdeMedioTesto
)

@Composable
fun WinningElevenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WinningElevenColors,
        content = content
    )
}

@Composable
private fun SfondoCampoVerticaleLeggero(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SfondoVerdeLeggero)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Bande orizzontali leggere sul campo verticale
            val bande = 6
            val altezzaBanda = h / bande
            for (i in 0 until bande) {
                if (i % 2 == 1) {
                    drawRect(
                        color = FasciaCampoLeggera,
                        topLeft = Offset(0f, i * altezzaBanda),
                        size = Size(w, altezzaBanda)
                    )
                }
            }

            // Perimetro del campo in verticale
            val margineX = w * 0.08f
            val margineY = h * 0.05f
            val campoW = w - (margineX * 2f)
            val campoH = h - (margineY * 2f)
            val tratto = Stroke(width = 2.5f)

            drawRect(
                color = LineeCampoSobrie,
                topLeft = Offset(margineX, margineY),
                size = Size(campoW, campoH),
                style = tratto
            )

            // Linea e cerchio di centrocampo
            val centroY = h * 0.5f
            drawLine(
                color = LineeCampoSobrie,
                start = Offset(margineX, centroY),
                end = Offset(w - margineX, centroY),
                strokeWidth = 2.5f
            )
            drawCircle(
                color = LineeCampoSobrie,
                radius = minOf(campoW, campoH) * 0.15f,
                center = Offset(w * 0.5f, centroY),
                style = tratto
            )

            // Aree di rigore superiore e inferiore
            val areaW = campoW * 0.52f
            val areaH = campoH * 0.13f
            val areaX = (w - areaW) * 0.5f

            drawRect(
                color = LineeCampoSobrie,
                topLeft = Offset(areaX, margineY),
                size = Size(areaW, areaH),
                style = tratto
            )
            drawRect(
                color = LineeCampoSobrie,
                topLeft = Offset(areaX, margineY + campoH - areaH),
                size = Size(areaW, areaH),
                style = tratto
            )
        }

        // Scritta centrale sobria in giallo oro
        Text(
            text = "WINNING ELEVEN",
            color = OroSobrio.copy(alpha = 0.28f),
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            letterSpacing = 2.5.sp,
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
    // 0 = Rosa, 1 = Top 11, 2 = Pesi Fonti
    var sezioneCorrente by remember { mutableIntStateOf(0) }
    var filtroRicerca by remember { mutableStateOf("") }
    var giocatoreSelezionato by remember { mutableStateOf<RisultatoSquadra?>(null) }
    var mostraInfoApp by remember { mutableStateOf(false) }

    val listaMostrata = remember(risultati, sezioneCorrente, filtroRicerca) {
        val base = if (sezioneCorrente == 1) {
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
                    containerColor = Color(0xFFF4F9F5).copy(alpha = 0.95f),
                    titleContentColor = OroTestoLeggibile,
                    actionIconContentColor = VerdeScuroTesto
                ),
                title = {
                    Column {
                        Text(
                            text = "Winning Eleven",
                            fontFamily = FontFamily.Serif,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = OroTestoLeggibile
                        )
                        if (ultimoAggiornamento.isNotBlank()) {
                            Text(
                                text = "Aggiornato: $ultimoAggiornamento",
                                fontSize = 10.sp,
                                color = VerdeMedioTesto,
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
                    // Apre subito il popup Info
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
            val itemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = VerdeScuroTesto,
                selectedTextColor = VerdeScuroTesto,
                indicatorColor = OroSobrio.copy(alpha = 0.25f),
                unselectedIconColor = VerdeMedioTesto,
                unselectedTextColor = VerdeMedioTesto
            )
            NavigationBar(
                containerColor = Color(0xFFF4F9F5).copy(alpha = 0.96f),
                tonalElevation = 2.dp
            ) {
                NavigationBarItem(
                    selected = sezioneCorrente == 0,
                    onClick = { sezioneCorrente = 0 },
                    icon = { Icon(Icons.Default.Groups, contentDescription = null) },
                    label = { Text("Rosa", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = sezioneCorrente == 1,
                    onClick = { sezioneCorrente = 1 },
                    icon = { Icon(Icons.Default.SportsSoccer, contentDescription = null) },
                    label = { Text("Top 11", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = sezioneCorrente == 2,
                    onClick = { sezioneCorrente = 2 },
                    icon = { Icon(Icons.Default.Tune, contentDescription = null) },
                    label = { Text("Pesi Fonti", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    colors = itemColors
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            SfondoCampoVerticaleLeggero()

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
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Caricamento dati...",
                                fontSize = 12.sp,
                                color = VerdeScuroTesto
                            )
                        }
                    }

                    sezioneCorrente == 0 || sezioneCorrente == 1 -> {
                        SchermataGiocatori(
                            risultati = listaMostrata,
                            totaleRosa = risultati.size,
                            isTop11 = sezioneCorrente == 1,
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
        containerColor = Color(0xFFF7FBF8),
        titleContentColor = OroTestoLeggibile,
        textContentColor = VerdeScuroTesto,
        title = {
            Text(
                text = "Winning Eleven",
                fontFamily = FontFamily.Serif,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Autore: Giordano Caroscio",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = OroTestoLeggibile
                )
                Text(
                    text = "Versione: 1.0.0",
                    fontSize = 12.sp
                )
                HorizontalDivider(color = LineeCampoSobrie)
                Text(
                    text = "Calcola la probabilità di titolarità per la rosa aggregando i dati delle fonti sportive con pesi personalizzabili.",
                    fontSize = 12.sp,
                    color = VerdeMedioTesto
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Chiudi", fontSize = 12.sp)
            }
        }
    )
}

@Composable
private fun SchermataGiocatori(
    risultati: List<RisultatoSquadra>,
    totaleRosa: Int,
    isTop11: Boolean,
    filtroRicerca: String,
    onFiltroChange: (String) -> Unit,
    erroreMessaggio: String?,
    onRicarica: () -> Unit,
    onSelezionaGiocatore: (RisultatoSquadra) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = onRicarica) {
                            Text("Riprova", fontSize = 11.sp)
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
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    color = VerdeScuroTesto
                ),
                label = { Text("Cerca giocatore o squadra", fontSize = 11.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SuperficieCardSobria,
                    unfocusedContainerColor = SuperficieCardSobria,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = LineeCampoSobrie
                )
            )
        }

        item {
            val intestazione = if (isTop11) {
                "Top 11 · ${risultati.size} selezionati"
            } else {
                "Rosa · $totaleRosa giocatori"
            }
            Text(
                text = intestazione,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = VerdeMedioTesto,
                modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
            )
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
    val infoSecondaria = buildString {
        if (item.giocatore.squadra.isNotBlank()) {
            append(item.giocatore.squadra)
            append(" · ")
        }
        append(item.giocatore.ruolo)
        append(" · ")
        append(item.statoSintetico)
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SuperficieCardSobria),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$posizione. ${item.giocatore.nome}",
                    fontFamily = FontFamily.Serif,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VerdeScuroTesto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = infoSecondaria,
                    fontSize = 10.sp,
                    color = VerdeMedioTesto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                color = OroSobrio.copy(alpha = 0.16f),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = probFormattata,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = OroTestoLeggibile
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
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeScuroTesto
                )
                OutlinedButton(
                    onClick = { onPesiChange(PesiFonti()) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Reset 1.0", fontSize = 11.sp, color = VerdeScuroTesto)
                }
            }
        }

        itemsIndexed(vociFonti) { _, (chiave, etichetta, valoreAttuale) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SuperficieCardSobria)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = etichetta, fontSize = 12.sp, color = VerdeScuroTesto)
                        Text(
                            text = String.format(Locale.ITALIAN, "%.1f", valoreAttuale),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = OroTestoLeggibile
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
        containerColor = Color(0xFFF7FBF8),
        titleContentColor = OroTestoLeggibile,
        textContentColor = VerdeScuroTesto,
        title = {
            Text(
                text = item.giocatore.nome,
                fontFamily = FontFamily.Serif,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "Probabilità pesata: ${String.format(Locale.ITALIAN, "%.1f%%", item.probPesata)}",
                    fontWeight = FontWeight.Bold,
                    color = OroTestoLeggibile,
                    fontSize = 12.sp
                )
                Text(text = "Stato: ${item.statoSintetico}", fontSize = 12.sp)
                HorizontalDivider(color = LineeCampoSobrie)
                if (item.giocatore.fonti.isEmpty()) {
                    Text("Nessun dettaglio disponibile dalle fonti.", fontSize = 11.sp)
                } else {
                    item.giocatore.fonti.forEach { (fonte, dett) ->
                        val statoInfo = if (dett.stato.isNotBlank()) " · ${dett.stato}" else ""
                        Text(
                            text = "• $fonte: ${String.format(Locale.ITALIAN, "%.1f%%", dett.valore)}$statoInfo",
                            fontSize = 11.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Chiudi", fontSize = 12.sp)
            }
        }
    )
}
