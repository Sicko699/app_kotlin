package com.francesco.trackthat.caratteristiche.common.ui.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas
import kotlin.math.roundToInt

/**
 * Componente Composable che disegna un grafico a torta (pie chart) usando Canvas.
 * Ogni fetta è rappresentata da un PieChartSlice con colore, valore e etichetta.
 * 
 * @param data Lista delle fette da visualizzare nel grafico
 * @param modifier Modificatore per personalizzare il layout
 * @param size Dimensione del grafico (larghezza e altezza)
 * @param strokeWidth Spessore del bordo per ogni fetta
 * @param strokeColor Colore del bordo delle fette
 */
@Composable
fun PieChart(
    data: List<PieChartSlice>,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    strokeWidth: Dp = 0.dp,
    strokeColor: Color = Color.White
) {
    if (data.isEmpty()) return

    val total = data.sumOf { it.value.toDouble() }.toFloat()

    Canvas(modifier = modifier.size(size)) {
        val centerX = this.size.width / 2f
        val centerY = this.size.height / 2f
        val radius = minOf(centerX, centerY) - strokeWidth.toPx() / 2f

        var startAngle = -90f

        data.forEach { slice ->
            val sweepAngle = slice.value / total * 360f

            // Disegna la fetta
            drawArc(
                color = slice.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                topLeft = androidx.compose.ui.geometry.Offset(
                    centerX - radius,
                    centerY - radius
                )
            )

            // Aggiungi bordo se specificato
            if (strokeWidth > 0.dp) {
                drawArc(
                    color = strokeColor,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true,
                    style = Stroke(width = strokeWidth.toPx()),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    topLeft = androidx.compose.ui.geometry.Offset(
                        centerX - radius,
                        centerY - radius
                    )
                )
            }

            startAngle += sweepAngle
        }
    }
}

/**
 * Data class che rappresenta una singola fetta del grafico a torta
 * @property label Etichetta descrittiva della fetta
 * @property value Valore numerico rappresentato dalla fetta
 * @property color Colore di visualizzazione della fetta
 */
data class PieChartSlice(
    val label: String,
    val value: Float,
    val color: Color
)

/**
 * Composable che mostra un grafico a torta completo di legenda con etichette,
 * valori e percentuali. Può essere visualizzato dentro una Card o come layout semplice.
 * 
 * @param data Lista delle fette da visualizzare
 * @param modifier Modificatore per personalizzare il layout
 * @param chartSize Dimensione del grafico a torta
 * @param showPercentages Se mostrare le percentuali nella legenda
 * @param showValues Se mostrare i valori assoluti nella legenda
 * @param strokeWidth Spessore del bordo delle fette
 * @param strokeColor Colore del bordo delle fette
 * @param useCard Se racchiudere il componente in una Card Material
 */
@Composable
fun PieChartWithLegend(
    data: List<PieChartSlice>,
    modifier: Modifier = Modifier,
    chartSize: Dp = 200.dp,
    showPercentages: Boolean = true,
    showValues: Boolean = false,
    strokeWidth: Dp = 2.dp,
    strokeColor: Color = Color.Transparent,
    useCard: Boolean = false
) {
    if (data.isEmpty()) return

    val total = data.sumOf { it.value.toDouble() }.toFloat()

    val content = @Composable {
        Column(
            modifier = Modifier.padding(if (useCard) 16.dp else 0.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Chart
            PieChart(
                data = data,
                size = chartSize,
                strokeWidth = strokeWidth,
                strokeColor = strokeColor
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Legend
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                data.forEach { slice ->
                    LegendItem(
                        slice = slice,
                        total = total,
                        showPercentages = showPercentages,
                        showValues = showValues
                    )
                }
            }
        }
    }

    if (useCard) {
        Card(
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            content()
        }
    } else {
        Box(modifier = modifier) {
            content()
        }
    }
}

/**
 * Composable privato che rappresenta una singola voce nella legenda del grafico.
 * Mostra l'indicatore colorato, l'etichetta e opzionalmente valori/percentuali.
 * 
 * @param slice La fetta del grafico da rappresentare
 * @param total Il valore totale per calcolare le percentuali
 * @param showPercentages Se mostrare la percentuale
 * @param showValues Se mostrare il valore assoluto
 */
@Composable
private fun LegendItem(
    slice: PieChartSlice,
    total: Float,
    showPercentages: Boolean,
    showValues: Boolean
) {
    val percentage = ((slice.value / total) * 100).roundToInt()

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Indicatore colore
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(
                    color = slice.color,
                    shape = CircleShape
                )
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Label
        Text(
            text = slice.label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // Valore e/o percentuale
        val valueText = buildString {
            if (showValues) {
                append(slice.value.roundToInt())
            }
            if (showPercentages) {
                if (showValues) append(" • ")
                append("${percentage}%")
            }
        }

        if (valueText.isNotEmpty()) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * Versione compatta del grafico a torta con legenda orizzontale.
 * Ideale per spazi ristretti o quando si vuole un layout più condensato.
 * 
 * @param data Lista delle fette da visualizzare
 * @param modifier Modificatore per personalizzare il layout
 * @param chartSize Dimensione del grafico (più piccola del normale)
 * @param showPercentages Se mostrare le percentuali nella legenda
 */
@Composable
fun CompactPieChartWithLegend(
    data: List<PieChartSlice>,
    modifier: Modifier = Modifier,
    chartSize: Dp = 120.dp,
    showPercentages: Boolean = true
) {
    if (data.isEmpty()) return

    val total = data.sumOf { it.value.toDouble() }.toFloat()

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Chart
        PieChart(
            data = data,
            size = chartSize,
            strokeWidth = 0.dp,
            strokeColor = Color.Transparent
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Legend compatta
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            data.forEach { slice ->
                val percentage = ((slice.value / total) * 100).roundToInt()

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(slice.color, CircleShape)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = slice.label,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (showPercentages) {
                        Text(
                            text = "${percentage}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}