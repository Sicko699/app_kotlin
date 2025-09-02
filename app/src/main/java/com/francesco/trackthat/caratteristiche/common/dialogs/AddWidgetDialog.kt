package com.francesco.trackthat.caratteristiche.common.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import android.content.Context
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.home.ui.WidgetType

@Composable
fun AddWidgetDialog(
    widgetDisponibili: List<WidgetType>,
    onAggiungi: (WidgetType) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = context.getString(R.string.add_widget_title),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = context.getString(R.string.close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (widgetDisponibili.isEmpty()) {
                    // Empty state
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            context.getString(R.string.all_widgets_added),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    // Widget list
                    Text(
                        text = context.getString(R.string.select_widget_message),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.heightIn(max = 300.dp)
                    ) {
                        items(widgetDisponibili) { tipo ->
                            WidgetOptionCard(
                                widget = tipo,
                                onSelect = { onAggiungi(tipo) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetOptionCard(
    widget: WidgetType,
    onSelect: () -> Unit
) {
    val context = LocalContext.current
    
    Card(
        onClick = onSelect,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = getWidgetIcon(widget),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = getWidgetTitle(widget, context),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = getWidgetDescription(widget, context),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Default.Add,
                contentDescription = context.getString(R.string.add),
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun getWidgetIcon(widget: WidgetType): ImageVector {
    return when (widget) {
        WidgetType.SALDO_TOTALE -> Icons.Default.AccountBalance
        WidgetType.ULTIME_TRANSAZIONI -> Icons.Default.List
        WidgetType.SPESE_PER_CATEGORIA -> Icons.Default.Category
        WidgetType.GRAFICO_TORTA_SPESE -> Icons.Default.PieChart
        WidgetType.OBIETTIVI_RISPARMIO -> Icons.Default.Savings
    }
}

private fun getWidgetTitle(widget: WidgetType, context: Context): String {
    return when (widget) {
        WidgetType.SALDO_TOTALE -> context.getString(R.string.widget_total_balance)
        WidgetType.ULTIME_TRANSAZIONI -> context.getString(R.string.widget_recent_transactions)
        WidgetType.SPESE_PER_CATEGORIA -> context.getString(R.string.widget_expenses_by_category)
        WidgetType.GRAFICO_TORTA_SPESE -> context.getString(R.string.widget_pie_chart_expenses)
        WidgetType.OBIETTIVI_RISPARMIO -> context.getString(R.string.widget_savings_goals)
    }
}

private fun getWidgetDescription(widget: WidgetType, context: Context): String {
    return when (widget) {
        WidgetType.SALDO_TOTALE -> context.getString(R.string.widget_total_balance_desc)
        WidgetType.ULTIME_TRANSAZIONI -> context.getString(R.string.widget_recent_transactions_desc)
        WidgetType.SPESE_PER_CATEGORIA -> context.getString(R.string.widget_expenses_by_category_desc)
        WidgetType.GRAFICO_TORTA_SPESE -> context.getString(R.string.widget_pie_chart_expenses_desc)
        WidgetType.OBIETTIVI_RISPARMIO -> context.getString(R.string.widget_savings_goals_desc)
    }
}
