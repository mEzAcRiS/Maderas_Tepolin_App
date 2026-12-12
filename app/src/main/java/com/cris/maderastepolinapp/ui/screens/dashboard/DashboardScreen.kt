package com.cris.maderastepolinapp.ui.screens.dashboard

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cris.maderastepolinapp.data.mock.MockData
import com.cris.maderastepolinapp.data.mock.SaleRow
import com.cris.maderastepolinapp.ui.components.KpiCard
import com.cris.maderastepolinapp.ui.components.MockModeChip
import com.cris.maderastepolinapp.ui.components.ProductRow
import com.cris.maderastepolinapp.ui.components.QuickAction
import com.cris.maderastepolinapp.ui.components.SectionTitle
import com.cris.maderastepolinapp.ui.theme.MaderasTepolinTheme
import com.cris.maderastepolinapp.ui.theme.SetStatusBarIconAppearance
import com.cris.maderastepolinapp.ui.theme.VinoSuave
import com.cris.maderastepolinapp.ui.theme.VinoTepolin
import com.cris.maderastepolinapp.util.formatMoney

@Composable
fun DashboardScreen(
    onSellClick: () -> Unit,
    onInventoryClick: () -> Unit,
    onExpenseClick: () -> Unit,
    onReportsClick: () -> Unit,
) {
    val brandColors = MaderasTepolinTheme.colors

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            DashboardHeader()
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(
                        label = "Ventas de hoy",
                        value = formatMoney(MockData.salesTodayCents),
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        caption = "Ejemplo",
                    )
                    KpiCard(
                        label = "Ganancia estimada",
                        value = formatMoney(MockData.profitTodayCents),
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        caption = "Ejemplo",
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(
                        label = "Gastos de hoy",
                        value = formatMoney(MockData.expensesTodayCents),
                        modifier = Modifier.weight(1f),
                        caption = "Ejemplo",
                    )
                    KpiCard(
                        label = "Ganancia neta",
                        value = formatMoney(MockData.netTodayCents),
                        modifier = Modifier.weight(1f),
                        caption = "Ejemplo",
                    )
                }
            }
        }

        item {
            SectionTitle(
                title = "Acciones rápidas",
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        item {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickAction(
                    icon = Icons.Filled.ShoppingCart,
                    label = "Vender",
                    onClick = onSellClick,
                    modifier = Modifier.weight(1f),
                )
                QuickAction(
                    icon = Icons.Filled.Add,
                    label = "Entrada",
                    onClick = onInventoryClick,
                    modifier = Modifier.weight(1f),
                )
                QuickAction(
                    icon = Icons.Filled.Warning,
                    label = "Gasto",
                    onClick = onExpenseClick,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            SectionTitle(
                title = "Existencias bajas",
                modifier = Modifier.padding(horizontal = 16.dp),
                actionLabel = "Inventario",
                onAction = onInventoryClick,
            )
        }

        if (MockData.lowStockProducts.isEmpty()) {
            item {
                Text(
                    text = "Sin existencias bajas por ahora.",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(MockData.lowStockProducts) { product ->
                ProductRow(
                    product = product,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onClick = onInventoryClick,
                    trailing = {
                        Surface(
                            shape = CircleShape,
                            color = brandColors.warningContainer,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(18.dp),
                                tint = brandColors.warning,
                            )
                        }
                    },
                )
            }
        }

        item {
            SectionTitle(
                title = "Últimas ventas",
                modifier = Modifier.padding(horizontal = 16.dp),
                actionLabel = "Reportes",
                onAction = onReportsClick,
            )
        }

        items(MockData.recentSales) { sale ->
            SaleRowCard(
                sale = sale,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondary,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(9.dp)
                                .size(20.dp),
                            tint = MaterialTheme.colorScheme.onSecondary,
                        )
                    }
                    Spacer(Modifier.size(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Inventario de ejemplo",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Valor estimado: ${formatMoney(MockData.totalInventoryValueCents)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardHeader() {
    SetStatusBarIconAppearance(lightIcons = true)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(listOf(VinoTepolin, VinoSuave)),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            ),
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Maderas Tepolín",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Buenos días, Administrador",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f),
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(22.dp),
                        tint = Color.White,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            MockModeChip()
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Resumen de hoy",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.75f),
            )
        }
    }
}

@Composable
private fun SaleRowCard(
    sale: SaleRow,
    modifier: Modifier = Modifier,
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
                    text = sale.folio,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${sale.time} · ${sale.paymentMethod} · ${sale.customer}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = formatMoney(sale.totalCents),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
