package com.cris.maderastepolinapp.ui.screens.reports

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cris.maderastepolinapp.data.mock.MockData
import com.cris.maderastepolinapp.ui.components.AppTopBar
import com.cris.maderastepolinapp.ui.components.BrandFilterChip
import com.cris.maderastepolinapp.ui.components.KpiCard
import com.cris.maderastepolinapp.ui.components.MockModeChip
import com.cris.maderastepolinapp.ui.components.ProductRow
import com.cris.maderastepolinapp.ui.components.SectionTitle
import com.cris.maderastepolinapp.ui.theme.BlancoPuro
import com.cris.maderastepolinapp.ui.theme.MaderasTepolinTheme
import com.cris.maderastepolinapp.util.formatMoney

private val periods = listOf("Hoy", "Semana", "Mes")
private val reportTypes = listOf("Resumen", "Ventas", "Gastos", "Inventario")

@Composable
fun ReportsScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    var selectedPeriod by rememberSaveable { mutableStateOf("Hoy") }
    var selectedReport by rememberSaveable { mutableStateOf("Resumen") }
    val brandColors = MaderasTepolinTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        AppTopBar(
            title = "Reportes",
            subtitle = "Indicadores del negocio",
            onBack = onBack,
            actions = {
                TextButton(onClick = {
                    onShowMessage("Exportación PDF/Excel disponible en la versión final.")
                }) {
                    Text("Exportar", color = BlancoPuro)
                }
            },
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(periods) { period ->
                        BrandFilterChip(
                            selected = selectedPeriod == period,
                            onClick = { selectedPeriod = period },
                            label = { Text(period) },
                        )
                    }
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(reportTypes) { report ->
                        BrandFilterChip(
                            selected = selectedReport == report,
                            onClick = { selectedReport = report },
                            label = { Text(report) },
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MockModeChip(modifier = Modifier.weight(1f, fill = false))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Periodo: $selectedPeriod",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            when (selectedReport) {
                "Resumen" -> {
                    item {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            KpiCard(
                                label = "Ventas del mes",
                                value = formatMoney(MockData.monthSalesCents),
                                modifier = Modifier.weight(1f),
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                caption = "Ejemplo",
                            )
                            KpiCard(
                                label = "Gastos del mes",
                                value = formatMoney(MockData.monthExpensesCents),
                                modifier = Modifier.weight(1f),
                                caption = "Ejemplo",
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            KpiCard(
                                label = "Ganancia bruta",
                                value = formatMoney(MockData.monthSalesCents - MockData.monthExpensesCents),
                                modifier = Modifier.weight(1f),
                                caption = "Ejemplo",
                            )
                            KpiCard(
                                label = "Valor inventario",
                                value = formatMoney(MockData.totalInventoryValueCents),
                                modifier = Modifier.weight(1f),
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                                caption = "Ejemplo",
                            )
                        }
                    }
                    item {
                        SalesChartCard()
                    }
                    item {
                        TopProductsCard()
                    }
                }

                "Ventas" -> {
                    items(MockData.recentSales) { sale ->
                        ReportRow(
                            title = sale.folio,
                            subtitle = "${sale.time} · ${sale.paymentMethod} · ${sale.customer}",
                            amount = formatMoney(sale.totalCents),
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }

                "Gastos" -> {
                    items(MockData.expenses) { expense ->
                        ReportRow(
                            title = expense.concept,
                            subtitle = "${expense.category} · ${expense.date}",
                            amount = "-${formatMoney(expense.amountCents)}",
                            amountColor = brandColors.accentText,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }

                else -> {
                    item {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            KpiCard(
                                label = "Productos",
                                value = MockData.products.size.toString(),
                                modifier = Modifier.weight(1f),
                                caption = "Ejemplo",
                            )
                            KpiCard(
                                label = "Existencia baja",
                                value = MockData.lowStockProducts.size.toString(),
                                modifier = Modifier.weight(1f),
                                caption = "Ejemplo",
                            )
                        }
                    }
                    item {
                        SectionTitle(
                            title = "Productos por reponer",
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                    items(MockData.lowStockProducts) { product ->
                        ProductRow(
                            product = product,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SalesChartCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Ventas de la semana",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Ejemplo visual, sin datos reales",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            val maxValue = MockData.weeklySales.maxOrNull() ?: 1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom,
            ) {
                MockData.weeklySales.forEachIndexed { index, value ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height((value.toFloat() / maxValue * 78).dp)
                                .background(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp),
                                ),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = MockData.weeklyLabels[index],
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopProductsCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Productos más vendidos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Ranking de ejemplo",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            MockData.topProducts.forEachIndexed { index, product ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = (index + 1).toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = product,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${100 - index * 15}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (index < MockData.topProducts.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun ReportRow(
    title: String,
    subtitle: String,
    amount: String,
    modifier: Modifier = Modifier,
    amountColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = amount,
                style = MaterialTheme.typography.titleSmall,
                color = amountColor,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
