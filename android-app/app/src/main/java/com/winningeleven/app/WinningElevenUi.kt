package com.winningeleven.app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsSoccer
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

enum class LivelloRischio(val etichetta: String, val sogliaMediaVoti: Double) {
    BASSO("Basso", 65.0),
    MEDIO("Medio", 55.0),
    ALTO("Alto", 40.0)
}

private enum class StatoDisciplinare {
    NESSUNO,
    SQUALIFICATO,
    INFORTUNATO
}

private val VerdeCampoScuro = Color(0xFF14532D)
private val VerdeCampoChiaro = Color(0xFF1E7E43)
private val SfondoChiaroBase = Color(0xFFE8F5EC)
private val SfondoChiaroStripe = Color(0xFFD6ECE0)
private val LineeCampoScuro = Color(0xFFE2FBE8).copy(alpha = 0.45f)
private val LineeCampoChiaro = Color(0xFF1B5E20).copy(alpha = 0.28f)

private val GialloNeon = Color(0xFFFACC15)
private val CianoAccento = Color(0xFF38BDF8)
private val CoralloAccento = Color(0xFFFB7185)
private val MentaAccento = Color(0xFF4ADE80)
private val RossoProb = Color(0xFFEF4444)
private val GialloProb = Color(0xFFFACC15)
private val VerdeProb = Color(0xFF22C55E)

private data class ModuloValidato(
    val etichetta: String,
    val difensori: Int,
    val centrocampisti: Int,
    val attaccanti: Int,
    val notaRegole: String
)

@Composable
fun WinningElevenTheme(
    temaScuro: Boolean = true,
    content: @Composable () -> Unit
) {
    val scheme = if (temaScuro) {
        darkColorScheme(
            primary = VerdeProb,
            onPrimary = Color(0xFF052E16),
            secondary = GialloNeon,
            background = VerdeCampoScuro,
            surface = Color(0xFF092A17).copy(alpha = 0.45f),
            onSurface = Color.White
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF166534),
            onPrimary = Color.White,
            secondary = GialloNeon,
            background = SfondoChiaroBase,
            surface = Color.White.copy(alpha = 0.55f),
            onSurface = Color.White
        )
    }

    MaterialTheme(
        colorScheme = scheme,
        content = content
    )
}

@Composable
private fun CoppaStilizzata(
    modifier: Modifier = Modifier,
    colore: Color = GialloNeon
) {
    Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 2.1f, cap = StrokeCap.Round)

        val coppaPath = Path().apply {
            moveTo(w * 0.24f, h * 0.16f)
            lineTo(w * 0.76f, h * 0.16f)
            quadraticTo(w * 0.74f, h * 0.56f, w * 0.50f, h * 0.60f)
            quadraticTo(w * 0.26f, h * 0.56f, w * 0.24f, h * 0.16f)
            close()
        }
        drawPath(path = coppaPath, color = colore, style = stroke)

        drawArc(
            color = colore,
            startAngle = -80f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(w * 0.10f, h * 0.20f),
            size = Size(w * 0.16f, h * 0.26f),
            style = stroke
        )
        drawArc(
            color = colore,
            startAngle = 100f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(w * 0.74f, h * 0.20f),
            size = Size(w * 0.16f, h * 0.26f),
            style = stroke
        )

        drawLine(
            color = colore,
            start = Offset(w * 0.50f, h * 0.60f),
            end = Offset(w * 0.50f, h * 0.80f),
            strokeWidth = 2.1f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = colore,
            start = Offset(w * 0.28f, h * 0.84f),
            end = Offset(w * 0.72f, h * 0.84f),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun SfondoCampoVerticaleRiquadrato(
    temaScuro: Boolean,
    paddingEsterno: PaddingValues,
    modifier: Modifier = Modifier
) {
    val baseColor = if (temaScuro) VerdeCampoScuro else SfondoChiaroBase
    val stripeColor = if (temaScuro) VerdeCampoChiaro else SfondoChiaroStripe
    val lineColor = if (temaScuro) LineeCampoScuro else LineeCampoChiaro

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(baseColor, stripeColor, baseColor)
                )
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingEsterno)
        ) {
            val w = size.width
            val h = size.height

            val bande = 8
            val altezzaBanda = h / bande
            for (i in 0 until bande) {
                if (i % 2 == 1) {
                    drawRect(
                        color = stripeColor.copy(alpha = 0.65f),
                        topLeft = Offset(0f, i * altezzaBanda),
                        size = Size(w, altezzaBanda)
                    )
                }
            }

            val margineX = w * 0.05f
            val margineY = h * 0.03f
            val campoW = w - (margineX * 2f)
            val campoH = h - (margineY * 2f)
            val tratto = Stroke(width = 3.2f)

            drawRoundRect(
                color = lineColor,
                topLeft = Offset(margineX, margineY),
                size = Size(campoW, campoH),
                cornerRadius = CornerRadius(8f, 8f),
                style = tratto
            )

            val centroY = h * 0.5f
            drawLine(
                color = lineColor,
                start = Offset(margineX, centroY),
                end = Offset(w - margineX, centroY),
                strokeWidth = 3.2f
            )
            drawCircle(
                color = lineColor,
                radius = minOf(campoW, campoH) * 0.16f,
                center = Offset(w * 0.5f, centroY),
                style = tratto
            )

            val areaW = campoW * 0.56f
            val areaH = campoH * 0.13f
            val areaX = (w - areaW) * 0.5f

            drawRect(
                color = lineColor,
                topLeft = Offset(areaX, margineY),
                size = Size(areaW, areaH),
                style = tratto
            )
            drawRect(
                color = lineColor,
                topLeft = Offset(areaX, margineY + campoH - areaH),
                size = Size(areaW, areaH),
                style = tratto
            )
        }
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

private fun rilevaStatoDisciplinare(item: RisultatoSquadra): StatoDisciplinare {
    val testi = buildString {
        append(item.statoSintetico.lowercase(Locale.ITALIAN))
        append(" ")
        item.giocatore.fonti.values.forEach { dett ->
            append(dett.stato.lowercase(Locale.ITALIAN))
            append(" ")
        }
    }
    return when {
        testi.contains("squal") || testi.contains("rosso") -> StatoDisciplinare.SQUALIFICATO
        testi.contains("inf") ||
            testi.contains("lesion") ||
            testi.contains("stop") ||
            testi.contains("ko") -> StatoDisciplinare.INFORTUNATO
        else -> StatoDisciplinare.NESSUNO
    }
}

@Composable
private fun IndicatoreStatoDestra(stato: StatoDisciplinare) {
    when (stato) {
        StatoDisciplinare.SQUALIFICATO -> {
            Box(
                modifier = Modifier
                    .width(11.dp)
                    .height(15.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFDC2626))
                    .border(1.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(2.dp))
            )
        }
        StatoDisciplinare.INFORTUNATO -> {
            Canvas(modifier = Modifier.size(15.dp)) {
                val spessore = size.minDimension * 0.34f
                val margine = size.minDimension * 0.15f
                drawRect(
                    color = Color(0xFFEF4444),
                    topLeft = Offset(margine, (size.height - spessore) / 2f),
                    size = Size(size.width - margine * 2f, spessore)
                )
                drawRect(
                    color = Color(0xFFEF4444),
                    topLeft = Offset((size.width - spessore) / 2f, margine),
                    size = Size(spessore, size.height - margine * 2f)
                )
            }
        }
        StatoDisciplinare.NESSUNO -> Unit
    }
}

private fun validaModuloPersonalizzato(input: String): ModuloValidato {
    val numeri = Regex("\\d+").findAll(input).mapNotNull { it.value.toIntOrNull() }.toList()
    if (numeri.size < 2) {
        return ModuloValidato(
            etichetta = "4-3-3",
            difensori = 4,
            centrocampisti = 3,
            attaccanti = 3,
            notaRegole = "Modulo impostato su 4-3-3 (1P, min 3D, max 3A)."
        )
    }

    var dif = numeri[0].coerceAtLeast(3)
    var att = if (numeri.size >= 3) numeri.last().coerceAtMost(3) else 2
    if (dif + att > 10) {
        att = (10 - dif).coerceIn(1, 3)
    }
    var cen = 10 - dif - att
    if (cen < 0) {
        dif = (10 - att).coerceAtLeast(3)
        cen = (10 - dif - att).coerceAtLeast(0)
    }

    val etichetta = "$dif-$cen-$att"
    val nota = if (etichetta != input.trim()) {
        "Adattato a $etichetta (1P, min 3D, max 3A)."
    } else {
        "Modulo valido: 1P + $dif D + $cen C + $att A."
    }

    return ModuloValidato(
        etichetta = etichetta,
        difensori = dif,
        centrocampisti = cen,
        attaccanti = att,
        notaRegole = nota
    )
}

private fun calcolaProbabilitaConRischio(
    item: RisultatoSquadra,
    rischio: LivelloRischio
): Double {
    val stato = rilevaStatoDisciplinare(item)
    if (stato == StatoDisciplinare.SQUALIFICATO || stato == StatoDisciplinare.INFORTUNATO) {
        return 0.0
    }

    val indiceMediaVoti = item.giocatore.fonti["fantamenne"]?.valore ?: item.probPesata
    val deltaRischio = when (rischio) {
        LivelloRischio.BASSO -> if (indiceMediaVoti >= rischio.sogliaMediaVoti) 5.0 else -8.0
        LivelloRischio.MEDIO -> 0.0
        LivelloRischio.ALTO -> if (indiceMediaVoti >= rischio.sogliaMediaVoti) 6.0 else -2.0
    }
    return (item.probPesata + deltaRischio).coerceIn(0.0, 100.0)
}

private fun separaTitolariEPanchina(
    risultati: List<RisultatoSquadra>,
    modulo: ModuloValidato,
    rischio: LivelloRischio
): Pair<List<Pair<String, RisultatoSquadra>>, List<RisultatoSquadra>> {
    val ordinati = risultati.sortedByDescending { calcolaProbabilitaConRischio(it, rischio) }
    val usati = mutableSetOf<Int>()
    val titolari = mutableListOf<Pair<String, RisultatoSquadra>>()

    fun pescaRuolo(reparto: String, letteraRuolo: String, quantita: Int) {
        var presi = 0
        ordinati.forEachIndexed { idx, item ->
            if (presi < quantita && idx !in usati && item.giocatore.ruolo.uppercase().startsWith(letteraRuolo)) {
                usati.add(idx)
                titolari.add(reparto to item)
                presi += 1
            }
        }
        if (presi < quantita) {
            ordinati.forEachIndexed { idx, item ->
                if (presi < quantita && idx !in usati) {
                    usati.add(idx)
                    titolari.add(reparto to item)
                    presi += 1
                }
            }
        }
    }

    pescaRuolo("POR", "P", 1)
    pescaRuolo("DIF", "D", modulo.difensori)
    pescaRuolo("CEN", "C", modulo.centrocampisti)
    pescaRuolo("ATT", "A", modulo.attaccanti)

    val panchina = ordinati.filterIndexed { idx, _ -> idx !in usati }
    return titolari to panchina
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
    // 0 = Rosa, 1 = Top 11, 2 = Settings
    var sezioneCorrente by remember { mutableIntStateOf(0) }
    var testoModulo by remember { mutableStateOf("4-3-3") }
    var livelloRischio by remember { mutableStateOf(LivelloRischio.MEDIO) }
    var temaScuro by remember { mutableStateOf(true) }
    var filtroRicerca by remember { mutableStateOf("") }
    var giocatoreSelezionato by remember { mutableStateOf<RisultatoSquadra?>(null) }
    var mostraInfoApp by remember { mutableStateOf(false) }

    val barColor = if (temaScuro) Color(0xFF072112).copy(alpha = 0.94f) else Color(0xFF14532D).copy(alpha = 0.94f)

    val infiniteTransition = rememberInfiniteTransition(label = "rotazione_ricarica")
    val angoloRotazione by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angolo_ricarica"
    )

    val moduloValidato = remember(testoModulo) {
        validaModuloPersonalizzato(testoModulo)
    }

    val (titolariCampo, panchinaDestra) = remember(risultati, moduloValidato, livelloRischio) {
        separaTitolariEPanchina(risultati, moduloValidato, livelloRischio)
    }

    val risultatiFiltrati = remember(risultati, filtroRicerca) {
        val query = LineupEngine.normalizzaTesto(filtroRicerca)
        if (query.isBlank()) {
            risultati
        } else {
            risultati.filter { item ->
                LineupEngine.normalizzaTesto(item.giocatore.nome).contains(query) ||
                    LineupEngine.normalizzaTesto(item.giocatore.squadra).contains(query)
            }
        }
    }

    WinningElevenTheme(temaScuro = temaScuro) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = barColor,
                        titleContentColor = GialloNeon,
                        actionIconContentColor = GialloNeon
                    ),
                    title = {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "WINNING ELEVEN",
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = GialloNeon
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                CoppaStilizzata(colore = GialloNeon)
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
                                tint = MentaAccento,
                                modifier = Modifier.rotate(if (isLoading) angoloRotazione else 0f)
                            )
                        }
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
                    containerColor = barColor,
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
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Settings", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = itemColors
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                SfondoCampoVerticaleRiquadrato(
                    temaScuro = temaScuro,
                    paddingEsterno = innerPadding
                )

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
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Aggiornamento in corso...",
                                    fontSize = 11.sp,
                                    color = Color.White
                                )
                            }
                        }

                        sezioneCorrente == 0 -> {
                            SchermataRosaPerRuoli(
                                risultati = risultatiFiltrati,
                                livelloRischio = livelloRischio,
                                filtroRicerca = filtroRicerca,
                                onFiltroChange = { filtroRicerca = it },
                                erroreMessaggio = erroreMessaggio,
                                onRicarica = onRicaricaDati,
                                onSelezionaGiocatore = { giocatoreSelezionato = it }
                            )
                        }

                        sezioneCorrente == 1 -> {
                            SchermataTop11CampoEPanchina(
                                testoModulo = testoModulo,
                                onTestoModuloChange = { testoModulo = it },
                                moduloValidato = moduloValidato,
                                titolariCampo = titolariCampo,
                                panchinaDestra = panchinaDestra,
                                livelloRischio = livelloRischio,
                                onSelezionaGiocatore = { giocatoreSelezionato = it }
                            )
                        }

                        else -> {
                            SchermataSettings(
                                livelloRischio = livelloRischio,
                                onRischioChange = { livelloRischio = it },
                                temaScuro = temaScuro,
                                onTemaChange = { temaScuro = it }
                            )
                        }
                    }
                }
            }
        }

        giocatoreSelezionato?.let { item ->
            DialogDettaglioFonti(
                item = item,
                probCalcolata = calcolaProbabilitaConRischio(item, livelloRischio),
                onDismiss = { giocatoreSelezionato = null }
            )
        }

        if (mostraInfoApp) {
            DialogInfoApp(onDismiss = { mostraInfoApp = false })
        }
    }
}

@Composable
private fun SchermataRosaPerRuoli(
    risultati: List<RisultatoSquadra>,
    livelloRischio: LivelloRischio,
    filtroRicerca: String,
    onFiltroChange: (String) -> Unit,
    erroreMessaggio: String?,
    onRicarica: () -> Unit,
    onSelezionaGiocatore: (RisultatoSquadra) -> Unit
) {
    val gruppiRuolo = remember(risultati) {
        listOf(
            "Portieri" to risultati.filter { it.giocatore.ruolo.trim().uppercase().startsWith("P") },
            "Difensori" to risultati.filter { it.giocatore.ruolo.trim().uppercase().startsWith("D") },
            "Centrocampisti" to risultati.filter { it.giocatore.ruolo.trim().uppercase().startsWith("C") },
            "Attaccanti" to risultati.filter { it.giocatore.ruolo.trim().uppercase().startsWith("A") }
        ).filter { it.second.isNotEmpty() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (erroreMessaggio != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CoralloAccento.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = erroreMessaggio,
                            color = Color.White,
                            fontSize = 10.sp,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onRicarica) {
                            Text("Riprova", fontSize = 10.sp, color = GialloNeon)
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
                shape = RoundedCornerShape(10.dp),
                textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = Color.White),
                label = { Text("Cerca giocatore o squadra", fontSize = 10.sp, color = GialloNeon) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Black.copy(alpha = 0.25f),
                    unfocusedContainerColor = Color.Black.copy(alpha = 0.20f),
                    focusedBorderColor = GialloNeon,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.45f),
                    cursorColor = GialloNeon
                )
            )
        }

        gruppiRuolo.forEach { (titoloRuolo, giocatori) ->
            item(key = "header_$titoloRuolo") {
                Text(
                    text = titoloRuolo.uppercase(),
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GialloNeon,
                    modifier = Modifier.padding(top = 4.dp, bottom = 1.dp, start = 2.dp)
                )
            }

            items(
                items = giocatori,
                key = { item -> "${titoloRuolo}_${item.giocatore.squadra}_${item.giocatore.nome}" }
            ) { item ->
                RigaGiocatoreRosa(
                    item = item,
                    probVisualizzata = calcolaProbabilitaConRischio(item, livelloRischio),
                    onClick = { onSelezionaGiocatore(item) }
                )
            }
        }
    }
}

@Composable
private fun RigaGiocatoreRosa(
    item: RisultatoSquadra,
    probVisualizzata: Double,
    onClick: () -> Unit
) {
    val probTesto = String.format(Locale.ITALIAN, "%.1f%%", probVisualizzata)
    val ruoloColore = coloreRuolo(item.giocatore.ruolo)
    val statoDisciplinare = rilevaStatoDisciplinare(item)

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.26f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 5.dp)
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
                        color = ruoloColore.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(5.dp)
                    ) {
                        Text(
                            text = item.giocatore.ruolo.ifBlank { "?" },
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ruoloColore
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.giocatore.nome,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = probTesto,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    IndicatoreStatoDestra(stato = statoDisciplinare)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            BarraTitolaritaGraduata(probabilita = probVisualizzata)
        }
    }
}

@Composable
private fun SchermataTop11CampoEPanchina(
    testoModulo: String,
    onTestoModuloChange: (String) -> Unit,
    moduloValidato: ModuloValidato,
    titolariCampo: List<Pair<String, RisultatoSquadra>>,
    panchinaDestra: List<RisultatoSquadra>,
    livelloRischio: LivelloRischio,
    onSelezionaGiocatore: (RisultatoSquadra) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Card(
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.28f))
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = GialloNeon,
                        modifier = Modifier.size(15.dp)
                    )
                    OutlinedTextField(
                        value = testoModulo,
                        onValueChange = onTestoModuloChange,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        label = {
                            Text("Modulo (1P · min 3D · max 3A)", fontSize = 9.sp, color = GialloNeon)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Black.copy(alpha = 0.20f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.15f),
                            focusedBorderColor = GialloNeon,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                            cursorColor = GialloNeon
                        )
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = moduloValidato.notaRegole,
                    fontSize = 9.sp,
                    color = MentaAccento,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.16f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                contentPadding = PaddingValues(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item {
                    Text(
                        text = "CAMPO (${moduloValidato.etichetta})",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GialloNeon
                    )
                }
                items(
                    items = titolariCampo,
                    key = { (rep, item) -> "campo_${rep}_${item.giocatore.nome}" }
                ) { (reparto, item) ->
                    val prob = calcolaProbabilitaConRischio(item, livelloRischio)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color.Black.copy(alpha = 0.30f))
                            .clickable { onSelezionaGiocatore(item) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$reparto · ${item.giocatore.nome}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = String.format(Locale.ITALIAN, "%.0f%%", prob),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            BarraTitolaritaGraduata(probabilita = prob)
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(0.85f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.24f))
                    .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(10.dp)),
                contentPadding = PaddingValues(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item {
                    Text(
                        text = "PANCHINA",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CianoAccento
                    )
                }
                items(
                    items = panchinaDestra,
                    key = { item -> "panch_${item.giocatore.squadra}_${item.giocatore.nome}" }
                ) { item ->
                    val prob = calcolaProbabilitaConRischio(item, livelloRischio)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color.Black.copy(alpha = 0.28f))
                            .clickable { onSelezionaGiocatore(item) }
                            .padding(horizontal = 5.dp, vertical = 4.dp)
                    ) {
                        Column {
                            Text(
                                text = "${item.giocatore.ruolo} · ${item.giocatore.nome}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = String.format(Locale.ITALIAN, "%.0f%%", prob),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SchermataSettings(
    livelloRischio: LivelloRischio,
    onRischioChange: (LivelloRischio) -> Unit,
    temaScuro: Boolean,
    onTemaChange: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.30f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "RISCHIO FORMAZIONE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GialloNeon
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Calcolato in base alla media voti e ai dati estratti da Fantamenne (rv.htm): Basso privilegia affidabilità e media solida, Medio bilancia, Alto valorizza opzioni più aggressive.",
                        fontSize = 10.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LivelloRischio.entries.forEach { rischio ->
                            val attivo = rischio == livelloRischio
                            FilterChip(
                                selected = attivo,
                                onClick = { onRischioChange(rischio) },
                                label = {
                                    Text(
                                        text = rischio.etichetta,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Color.Black.copy(alpha = 0.25f),
                                    labelColor = Color.White,
                                    selectedContainerColor = GialloNeon,
                                    selectedLabelColor = Color(0xFF052E16)
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.30f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TEMA SCHERMO",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GialloNeon
                        )
                        Text(
                            text = if (temaScuro) "Tema scuro attivo" else "Tema chiaro attivo",
                            fontSize = 10.sp,
                            color = Color.White
                        )
                    }
                    Switch(
                        checked = !temaScuro,
                        onCheckedChange = { chiaroAttivo -> onTemaChange(!chiaroAttivo) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF052E16),
                            checkedTrackColor = GialloNeon
                        )
                    )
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
            .height(5.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.16f))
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
        containerColor = Color(0xFF072112),
        titleContentColor = GialloNeon,
        textContentColor = Color.White,
        shape = RoundedCornerShape(14.dp),
        title = {
            Text(
                text = "WINNING ELEVEN",
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = GialloNeon
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Autore: Giordano Caroscio", fontSize = 11.sp, color = GialloNeon)
                Text("Versione: 1.0.0", fontSize = 11.sp, color = MentaAccento)
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                Text(
                    text = "Calcola la titolarità della rosa con modulo personalizzabile, campo e panchina laterale.",
                    fontSize = 11.sp,
                    color = Color.White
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
                Text("OK", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    )
}

@Composable
private fun DialogDettaglioFonti(
    item: RisultatoSquadra,
    probCalcolata: Double,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF072112),
        titleContentColor = GialloNeon,
        textContentColor = Color.White,
        shape = RoundedCornerShape(14.dp),
        title = {
            Text(
                text = item.giocatore.nome,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Probabilità: ${String.format(Locale.ITALIAN, "%.1f%%", probCalcolata)}",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 11.sp
                )
                Text(text = "Stato: ${item.statoSintetico}", fontSize = 11.sp, color = CianoAccento)
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                if (item.giocatore.fonti.isEmpty()) {
                    Text("Nessun dettaglio disponibile dalle fonti.", fontSize = 10.sp, color = Color.White)
                } else {
                    item.giocatore.fonti.forEach { (fonte, dett) ->
                        val statoInfo = if (dett.stato.isNotBlank()) " · ${dett.stato}" else ""
                        Text(
                            text = "• $fonte: ${String.format(Locale.ITALIAN, "%.1f%%", dett.valore)}$statoInfo",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color.White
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
                Text("Chiudi", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    )
}
