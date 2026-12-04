package com.winningeleven.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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

// Palette moderna, vivace e giovanile su campo verde
private val VerdeCampoBase = Color(0xFF166534)
private val VerdeCampoStripe = Color(0xFF1E7E43)
private val LineeCampoBright = Color(0xFFE2FBE8).copy(alpha = 0.45f)
private val GialloNeon = Color(0xFFFACC15)
private val CianoAccento = Color(0xFF38BDF8)
private val CoralloAccento = Color(0xFFFB7185)
private val MentaAccento = Color(0xFF4ADE80)
private val CardVetroScuro = Color(0xFF092A17).copy(alpha = 0.78f)
private val TopBottomBarScuro = Color(0xFF072112).copy(alpha = 0.95f)

private val RossoProb = Color(0xFFEF4444)
private val GialloProb = Color(0xFFFACC15)
private val VerdeProb = Color(0xFF22C55E)

private data class ModuloTattico(
    val nome: String,
    val difensori: Int,
    val centrocampisti: Int,
    val attaccanti: Int
)

private val MODULI_DISPONIBILI = listOf(
    ModuloTattico("4-3-3", 4, 3, 3),
    ModuloTattico("4-4-2", 4, 4, 2),
    ModuloTattico("3-5-2", 3, 5, 2),
    ModuloTattico("3-4-3", 3, 4, 3),
    ModuloTattico("4-2-3-1", 4, 5, 1),
    ModuloTattico("5-3-2", 5, 3, 2),
    ModuloTattico("5-4-1", 5, 4, 1),
    ModuloTattico("4-3-2-1", 4, 5, 1),
    ModuloTattico("3-4-1-2", 3, 5, 2),
    ModuloTattico("4-1-4-1", 4, 5, 1)
)

private val WinningElevenColors = lightColorScheme(
    primary = Color(0xFF22C55E),
    onPrimary = Color(0xFF052E16),
    primaryContainer = Color(0xFF14532D),
    onPrimaryContainer = GialloNeon,
    secondary = GialloNeon,
    onSecondary = Color(0xFF052E16),
    secondaryContainer = Color(0xFF1E3A8A),
    onSecondaryContainer = CianoAccento,
    background = VerdeCampoBase,
    surface = CardVetroScuro,
    onSurface = GialloNeon,
    onSurfaceVariant = CianoAccento
)

@Composable
fun WinningElevenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WinningElevenColors,
        content = content
    )
}

@Composable
private fun SfondoCampoVerticaleModerno(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(VerdeCampoBase, Color(0xFF14532D), VerdeCampoBase)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val bande = 8
            val altezzaBanda = h / bande
            for (i in 0 until bande) {
                if (i % 2 == 1) {
                    drawRect(
                        color = VerdeCampoStripe.copy(alpha = 0.85f),
                        topLeft = Offset(0f, i * altezzaBanda),
                        size = Size(w, altezzaBanda)
                    )
                }
            }

            val margineX = w * 0.06f
            val margineY = h * 0.04f
            val campoW = w - (margineX * 2f)
            val campoH = h - (margineY * 2f)
            val tratto = Stroke(width = 4f)

            drawRect(
                color = LineeCampoBright,
                topLeft = Offset(margineX, margineY),
                size = Size(campoW, campoH),
                style = tratto
            )

            val centroY = h * 0.5f
            drawLine(
                color = LineeCampoBright,
                start = Offset(margineX, centroY),
                end = Offset(w - margineX, centroY),
                strokeWidth = 4f
            )
            drawCircle(
                color = LineeCampoBright,
                radius = minOf(campoW, campoH) * 0.17f,
                center = Offset(w * 0.5f, centroY),
                style = tratto
            )

            val areaW = campoW * 0.56f
            val areaH = campoH * 0.14f
            val areaX = (w - areaW) * 0.5f

            val piccolaW = campoW * 0.28f
            val piccolaH = campoH * 0.06f
            val piccolaX = (w - piccolaW) * 0.5f

            drawRect(
                color = LineeCampoBright,
                topLeft = Offset(areaX, margineY),
                size = Size(areaW, areaH),
                style = tratto
            )
            drawRect(
                color = LineeCampoBright,
                topLeft = Offset(piccolaX, margineY),
                size = Size(piccolaW, piccolaH),
                style = tratto
            )
            drawRect(
                color = LineeCampoBright,
                topLeft = Offset(areaX, margineY + campoH - areaH),
                size = Size(areaW, areaH),
                style = tratto
            )
            drawRect(
                color = LineeCampoBright,
                topLeft = Offset(piccolaX, margineY + campoH - piccolaH),
                size = Size(piccolaW, piccolaH),
                style = tratto
            )
        }

        Text(
            text = "WINNING ELEVEN",
            color = GialloNeon.copy(alpha = 0.22f),
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Black,
            fontSize = 24.sp,
            letterSpacing = 4.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
        )
    }
}

private fun coloreRuolo(ruolo: String): Color {
    return when (ruolo.trim().uppercase().firstOrNull()) {
        'P' -> CianoAccento
        'D' -> MentaAccento
        'C' -> GialloNeon
        'A' -> CoralloAccento
        else -> GialloNeon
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
    // 0 = Rosa, 1 = Top 11, 2 = Modulo, 3 = Pesi Fonti
    var sezioneCorrente by remember { mutableIntStateOf(0) }
    var moduloSelezionato by remember { mutableStateOf(MODULI_DISPONIBILI.first()) }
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

    val undiciModulo = remember(risultati, moduloSelezionato) {
        selezionaPerModulo(risultati, moduloSelezionato)
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TopBottomBarScuro,
                    titleContentColor = GialloNeon,
                    actionIconContentColor = GialloNeon
                ),
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "WINNING ELEVEN",
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp,
                                color = GialloNeon
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = CianoAccento.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "LIVE",
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CianoAccento
                                )
                            }
                        }
                        if (ultimoAggiornamento.isNotBlank()) {
                            Text(
                                text = "Sync: $ultimoAggiornamento",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = MentaAccento,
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
                            contentDescription = "Ricarica dati",
                            tint = MentaAccento
                        )
                    }
                    // Apre subito il popup Info
                    IconButton(onClick = { mostraInfoApp = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Info app",
                            tint = GialloNeon
                        )
                    }
                }
            )
        },
        bottomBar = {
            val itemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF052E16),
                selectedTextColor = GialloNeon,
                indicatorColor = GialloNeon,
                unselectedIconColor = CianoAccento.copy(alpha = 0.85f),
                unselectedTextColor = GialloNeon.copy(alpha = 0.75f)
            )
            NavigationBar(
                containerColor = TopBottomBarScuro,
                tonalElevation = 4.dp
            ) {
                NavigationBarItem(
                    selected = sezioneCorrente == 0,
                    onClick = { sezioneCorrente = 0 },
                    icon = { Icon(Icons.Default.Groups, contentDescription = null) },
                    label = { Text("Rosa", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = sezioneCorrente == 1,
                    onClick = { sezioneCorrente = 1 },
                    icon = { Icon(Icons.Default.SportsSoccer, contentDescription = null) },
                    label = { Text("Top 11", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = sezioneCorrente == 2,
                    onClick = { sezioneCorrente = 2 },
                    icon = { Icon(Icons.Default.GridView, contentDescription = null) },
                    label = { Text("Modulo", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = sezioneCorrente == 3,
                    onClick = { sezioneCorrente = 3 },
                    icon = { Icon(Icons.Default.Tune, contentDescription = null) },
                    label = { Text("Pesi Fonti", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = itemColors
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            SfondoCampoVerticaleModerno()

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
                            CircularProgressIndicator(color = GialloNeon)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Caricamento formazioni...",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GialloNeon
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

                    sezioneCorrente == 2 -> {
                        SchermataModulo(
                            moduloSelezionato = moduloSelezionato,
                            onModuloChange = { moduloSelezionato = it },
                            undici = undiciModulo,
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

private fun selezionaPerModulo(
    risultati: List<RisultatoSquadra>,
    modulo: ModuloTattico
): List<Pair<String, RisultatoSquadra>> {
    val ordinati = risultati.sortedByDescending { it.probPesata }
    val usati = mutableSetOf<Int>()
    val formazioni = mutableListOf<Pair<String, RisultatoSquadra>>()

    fun pescaRuolo(reparto: String, letteraRuolo: String, quantita: Int) {
        var presi = 0
        ordinati.forEachIndexed { idx, item ->
            if (presi < quantita && idx !in usati && item.giocatore.ruolo.uppercase().startsWith(letteraRuolo)) {
                usati.add(idx)
                formazioni.add(reparto to item)
                presi += 1
            }
        }
        if (presi < quantita) {
            ordinati.forEachIndexed { idx, item ->
                if (presi < quantita && idx !in usati) {
                    usati.add(idx)
                    formazioni.add(reparto to item)
                    presi += 1
                }
            }
        }
    }

    pescaRuolo("POR", "P", 1)
    pescaRuolo("DIF", "D", modulo.difensori)
    pescaRuolo("CEN", "C", modulo.centrocampisti)
    pescaRuolo("ATT", "A", modulo.attaccanti)

    return formazioni
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SchermataModulo(
    moduloSelezionato: ModuloTattico,
    onModuloChange: (ModuloTattico) -> Unit,
    undici: List<Pair<String, RisultatoSquadra>>,
    onSelezionaGiocatore: (RisultatoSquadra) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "MODULO · ${moduloSelezionato.nome}",
                fontFamily = FontFamily.SansSerif,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = GialloNeon
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MODULI_DISPONIBILI.forEach { modulo ->
                    val selezionato = modulo.nome == moduloSelezionato.nome
                    FilterChip(
                        selected = selezionato,
                        onClick = { onModuloChange(modulo) },
                        shape = RoundedCornerShape(10.dp),
                        label = {
                            Text(
                                text = modulo.nome,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CardVetroScuro,
                            labelColor = CianoAccento,
                            selectedContainerColor = GialloNeon,
                            selectedLabelColor = Color(0xFF052E16)
                        )
                    )
                }
            }
        }

        itemsIndexed(
            items = undici,
            key = { idx, (reparto, item) -> "mod_${reparto}_${item.giocatore.nome}_$idx" }
        ) { idx, (reparto, item) ->
            val probFormattata = String.format(Locale.ITALIAN, "%.1f%%", item.probPesata)
            val badgeColor = coloreRuolo(item.giocatore.ruolo)

            Card(
                onClick = { onSelezionaGiocatore(item) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardVetroScuro)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = badgeColor.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = reparto,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = badgeColor
                                )
                            }
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "${idx + 1}. ${item.giocatore.nome}",
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = GialloNeon,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = probFormattata,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GialloNeon
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    BarraTitolaritaGraduata(probabilita = item.probPesata)
                }
            }
        }
    }
}

@Composable
private fun BarraTitolaritaGraduata(probabilita: Double) {
    val frazione = (probabilita / 100.0).coerceIn(0.0, 1.0).toFloat()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.14f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction = frazione)
                .fillMaxHeight()
                .clip(RoundedCornerShape(999.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(RossoProb, GialloProb, VerdeProb)
                    )
                )
        )
    }
}

@Composable
private fun DialogInfoApp(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TopBottomBarScuro,
        titleContentColor = GialloNeon,
        textContentColor = GialloNeon,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "WINNING ELEVEN",
                fontFamily = FontFamily.SansSerif,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = GialloNeon
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Autore: Giordano Caroscio",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CianoAccento
                )
                Text(
                    text = "Versione: 1.0.0",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = MentaAccento
                )
                HorizontalDivider(color = GialloNeon.copy(alpha = 0.2f))
                Text(
                    text = "Calcola la probabilità di titolarità della tua rosa incrociando le fonti con pesi e moduli su misura.",
                    fontSize = 12.sp,
                    color = GialloNeon
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GialloNeon,
                    contentColor = Color(0xFF052E16)
                )
            ) {
                Text("OK", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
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
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CoralloAccento.copy(alpha = 0.22f)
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
                            color = GialloNeon,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = onRicarica) {
                            Text("Riprova", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CianoAccento)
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
                shape = RoundedCornerShape(12.dp),
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    color = GialloNeon
                ),
                label = { Text("Cerca giocatore o squadra", fontSize = 11.sp, color = CianoAccento) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardVetroScuro,
                    unfocusedContainerColor = CardVetroScuro,
                    focusedBorderColor = GialloNeon,
                    unfocusedBorderColor = CianoAccento.copy(alpha = 0.5f),
                    cursorColor = GialloNeon
                )
            )
        }

        item {
            val intestazione = if (isTop11) {
                "TOP 11 · ${risultati.size} GIOCATORI"
            } else {
                "ROSA · $totaleRosa GIOCATORI"
            }
            Text(
                text = intestazione,
                fontFamily = FontFamily.SansSerif,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
                color = GialloNeon,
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
    val ruoloColore = coloreRuolo(item.giocatore.ruolo)
    val infoSecondaria = buildString {
        if (item.giocatore.squadra.isNotBlank()) {
            append(item.giocatore.squadra)
            append(" · ")
        }
        append(item.statoSintetico)
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardVetroScuro)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = ruoloColore.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.giocatore.ruolo.ifBlank { "?" },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ruoloColore
                        )
                    }
                    Spacer(modifier = Modifier.width(7.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$posizione. ${item.giocatore.nome}",
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GialloNeon,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = infoSecondaria,
                            fontSize = 10.sp,
                            color = CianoAccento,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = GialloNeon.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = probFormattata,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GialloNeon
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))
            BarraTitolaritaGraduata(probabilita = item.probPesata)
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
                    text = "PESI FONTI (0.0 - 2.0)",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GialloNeon
                )
                OutlinedButton(
                    onClick = { onPesiChange(PesiFonti()) },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Reset 1.0", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CianoAccento)
                }
            }
        }

        itemsIndexed(vociFonti) { _, (chiave, etichetta, valoreAttuale) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardVetroScuro)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = etichetta, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GialloNeon)
                        Text(
                            text = String.format(Locale.ITALIAN, "%.1f", valoreAttuale),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MentaAccento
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
                        valueRange = 0f..2f,
                        colors = SliderDefaults.colors(
                            thumbColor = GialloNeon,
                            activeTrackColor = MentaAccento,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        )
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
        containerColor = TopBottomBarScuro,
        titleContentColor = GialloNeon,
        textContentColor = GialloNeon,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = item.giocatore.nome,
                fontFamily = FontFamily.SansSerif,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = GialloNeon
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "Probabilità pesata: ${String.format(Locale.ITALIAN, "%.1f%%", item.probPesata)}",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    color = MentaAccento,
                    fontSize = 12.sp
                )
                Text(text = "Stato: ${item.statoSintetico}", fontSize = 12.sp, color = CianoAccento)
                HorizontalDivider(color = GialloNeon.copy(alpha = 0.2f))
                if (item.giocatore.fonti.isEmpty()) {
                    Text("Nessun dettaglio disponibile dalle fonti.", fontSize = 11.sp, color = GialloNeon)
                } else {
                    item.giocatore.fonti.forEach { (fonte, dett) ->
                        val statoInfo = if (dett.stato.isNotBlank()) " · ${dett.stato}" else ""
                        Text(
                            text = "• $fonte: ${String.format(Locale.ITALIAN, "%.1f%%", dett.valore)}$statoInfo",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = GialloNeon
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GialloNeon,
                    contentColor = Color(0xFF052E16)
                )
            ) {
                Text("Chiudi", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    )
}
