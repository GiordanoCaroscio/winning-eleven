package com.winningeleven.app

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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale

private val DarkPalette = darkColorScheme(
    primary = Color(0xFF38BDF8),
    secondary = Color(0xFF22C55E),
    background = Color(0xFF090D16),
    surface = Color(0xFF111827),
    surfaceVariant = Color(0xFF1E293B),
    onPrimary = Color(0xFF041019),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFF94A3B8)
)

@Composable
fun WinningElevenTheme(
    temaScuro: Boolean = true,
    content: @Composable () -> Unit
) {
    val scheme = if (temaScuro) DarkPalette else DarkPalette
    MaterialTheme(
        colorScheme = scheme,
        content = content
    )
}

@Composable
fun SfondoCampoVerticaleRiquadrato(
    modifier: Modifier = Modifier
) {
    val lineColor = Color.White.copy(alpha = 0.24f)
    val stripeColor = Color(0xFF16A34A)
    val basePitchColor = Color(0xFF14532D)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            color = basePitchColor,
            topLeft = Offset.Zero,
            size = Size(w, h)
        )

        val bande = 8
        val altezzaBanda: Float = h / bande.toFloat()

        for (i in 0 until bande) {
            if (i % 2 == 1) {
                drawRect(
                    color = stripeColor.copy(alpha = 0.35f),
                    topLeft = Offset(0f, i.toFloat() * altezzaBanda),
                    size = Size(w, altezzaBanda)
                )
            }
        }

        val margine = w * 0.06f
        val campoW = (w - margine * 2f).coerceAtLeast(1f)
        val campoH = (h - margine * 2f).coerceAtLeast(1f)
        val strokeWidth = 2.dp.toPx()

        drawRect(
            color = lineColor,
            topLeft = Offset(margine, margine),
            size = Size(campoW, campoH),
            style = Stroke(width = strokeWidth)
        )

        val centroY = margine + campoH * 0.5f
        drawLine(
            color = lineColor,
            start = Offset(margine, centroY),
            end = Offset(margine + campoW, centroY),
            strokeWidth = strokeWidth
        )

        drawCircle(
            color = lineColor,
            radius = campoW * 0.16f,
            center = Offset(w * 0.5f, centroY),
            style = Stroke(width = strokeWidth)
        )

        val areaW = campoW * 0.54f
        val areaH = campoH * 0.16f
        val areaLeft = w * 0.5f - areaW * 0.5f

        drawRect(
            color = lineColor,
            topLeft = Offset(areaLeft, margine),
            size = Size(areaW, areaH),
            style = Stroke(width = strokeWidth)
        )

        drawRect(
            color = lineColor,
            topLeft = Offset(areaLeft, margine + campoH - areaH),
            size = Size(areaW, areaH),
            style = Stroke(width = strokeWidth)
        )
    }
}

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
    var filtroRicerca by remember { mutableStateOf("") }
    var soloTopUndici by remember { mutableStateOf(false) }
    var mostraPannelloPesi by remember { mutableStateOf(false) }

    val baseLista = remember(risultati, soloTopUndici) {
        if (soloTopUndici) {
            LineupEngine.estraiTopUndici(risultati, limite = 11)
        } else {
            risultati
        }
    }

    val listaFiltrata = remember(baseLista, filtroRicerca) {
        val queryNorm = LineupEngine.normalizzaTesto(filtroRicerca)
        if (queryNorm.isBlank()) {
            baseLista
        } else {
            baseLista.filter { item ->
                val nomeNorm = LineupEngine.normalizzaTesto(item.giocatore.nome)
                val squadraNorm = LineupEngine.normalizzaTesto(item.giocatore.squadra)
                val ruoloNorm = LineupEngine.normalizzaTesto(item.giocatore.ruolo)
                nomeNorm.contains(queryNorm) ||
                    squadraNorm.contains(queryNorm) ||
                    ruoloNorm.contains(queryNorm)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SfondoCampoVerticaleRiquadrato(modifier = Modifier.fillMaxSize())

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC090D16))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            IntestazioneApp(
                ultimoAggiornamento = ultimoAggiornamento,
                isLoading = isLoading,
                mostraPannelloPesi = mostraPannelloPesi,
                onTogglePesi = { mostraPannelloPesi = !mostraPannelloPesi },
                onRicaricaDati = onRicaricaDati
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = filtroRicerca,
                onValueChange = { filtroRicerca = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Cerca giocatore, squadra o ruolo...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cerca"
                    )
                },
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !soloTopUndici,
                    onClick = { soloTopUndici = false },
                    label = { Text("Tutti (${risultati.size})") }
                )
                FilterChip(
                    selected = soloTopUndici,
                    onClick = { soloTopUndici = true },
                    label = { Text("Top 11") }
                )
            }

            if (mostraPannelloPesi) {
                Spacer(modifier = Modifier.height(8.dp))
                PannelloPesiFonti(
                    pesi = pesi,
                    onAggiornaPesi = onAggiornaPesi
                )
            }

            if (!erroreMessaggio.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xFF450A0A),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = erroreMessaggio,
                        color = Color(0xFFFCA5A5),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (isLoading && risultati.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (listaFiltrata.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Nessun giocatore trovato",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onRicaricaDati) {
                            Text("Aggiorna dati")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = listaFiltrata,
                        key = { "${it.giocatore.squadra}_${it.giocatore.nome}" }
                    ) { item ->
                        CardGiocatore(item = item)
                    }
                }
            }
        }
    }
}

@Composable
private fun IntestazioneApp(
    ultimoAggiornamento: String,
    isLoading: Boolean,
    mostraPannelloPesi: Boolean,
    onTogglePesi: () -> Unit,
    onRicaricaDati: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "WINNING ELEVEN",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (ultimoAggiornamento.isNotBlank()) {
                    "Aggiornato: $ultimoAggiornamento"
                } else {
                    "Probabilità titolari e fonti"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onTogglePesi) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Pesi fonti",
                    tint = if (mostraPannelloPesi) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }

            IconButton(
                onClick = onRicaricaDati,
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Ricarica dati",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun PannelloPesiFonti(
    pesi: PesiFonti,
    onAggiornaPesi: (PesiFonti) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Pesi fonti",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))

            RigaPeso(
                etichetta = "Gazzetta",
                valore = pesi.gazzetta,
                onChange = { onAggiornaPesi(pesi.copy(gazzetta = it)) }
            )
            RigaPeso(
                etichetta = "Fantacalcio",
                valore = pesi.fantacalcio,
                onChange = { onAggiornaPesi(pesi.copy(fantacalcio = it)) }
            )
            RigaPeso(
                etichetta = "SOS Fanta",
                valore = pesi.sosFanta,
                onChange = { onAggiornaPesi(pesi.copy(sosFanta = it)) }
            )
            RigaPeso(
                etichetta = "Fanta Più 3",
                valore = pesi.fantaPiu3,
                onChange = { onAggiornaPesi(pesi.copy(fantaPiu3 = it)) }
            )
            RigaPeso(
                etichetta = "Sky Sport",
                valore = pesi.skySport,
                onChange = { onAggiornaPesi(pesi.copy(skySport = it)) }
            )
            RigaPeso(
                etichetta = "Tutto il Calcio",
                valore = pesi.tuttoIlCalcio,
                onChange = { onAggiornaPesi(pesi.copy(tuttoIlCalcio = it)) }
            )
        }
    }
}

@Composable
private fun RigaPeso(
    etichetta: String,
    valore: Double,
    onChange: (Double) -> Unit
) {
    val valoreFmt = String.format(Locale.ITALIAN, "%.1f", valore)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = etichetta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(104.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Slider(
            value = valore.toFloat().coerceIn(0f, 3f),
            onValueChange = { onChange(it.toDouble()) },
            valueRange = 0f..3f,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valoreFmt,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(34.dp)
        )
    }
}

@Composable
private fun CardGiocatore(
    item: RisultatoSquadra
) {
    var espanso by remember(item.giocatore.nome, item.giocatore.squadra) {
        mutableStateOf(false)
    }

    val probFmt = String.format(Locale.ITALIAN, "%.0f%%", item.probPesata)
    val badgeColore = when {
        item.statoSintetico.contains("Squal", ignoreCase = true) ||
            item.statoSintetico.contains("Infort", ignoreCase = true) -> Color(0xFFEF4444)
        item.probPesata >= 75.0 -> Color(0xFF22C55E)
        item.probPesata >= 45.0 -> Color(0xFFF59E0B)
        else -> Color(0xFF64748B)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { espanso = !espanso }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.giocatore.nome,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = listOfNotNull(
                            item.giocatore.squadra.takeIf { it.isNotBlank() },
                            item.giocatore.ruolo.takeIf { it.isNotBlank() }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = probFmt,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeColore
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeColore.copy(alpha = 0.16f))
                            .border(1.dp, badgeColore.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.statoSintetico,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColore,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (espanso && item.giocatore.fonti.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))

                item.giocatore.fonti.forEach { (fonte, dett) ->
                    val valFmt = String.format(Locale.ITALIAN, "%.1f", dett.valore)
                    val dettagliTesto = if (dett.stato.isNotBlank()) {
                        "$valFmt • ${dett.stato}"
                    } else {
                        valFmt
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = fonte,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = dettagliTesto,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
