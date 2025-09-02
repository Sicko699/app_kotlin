package com.francesco.trackthat.caratteristiche.home.ui

import androidx.annotation.StringRes
import com.francesco.trackthat.R

/**
 * Enum che definisce i tipi di widget disponibili nella home page
 * @param titoloRes Risorsa stringa per il titolo del widget
 */
enum class WidgetType(@StringRes val titoloRes: Int) {
    SALDO_TOTALE(R.string.widget_total_balance),
    ULTIME_TRANSAZIONI(R.string.widget_recent_transactions),
    SPESE_PER_CATEGORIA(R.string.widget_expenses_by_category),
    GRAFICO_TORTA_SPESE(R.string.widget_pie_chart_expenses),
    OBIETTIVI_RISPARMIO(R.string.widget_savings_goals)
}
