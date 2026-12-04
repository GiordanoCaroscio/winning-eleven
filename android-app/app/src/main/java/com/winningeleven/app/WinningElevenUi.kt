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
import androidx.compose.foundation.layout.widthIn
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
            val campoW = w - (
