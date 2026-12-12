package com.cris.maderastepolinapp.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.cris.maderastepolinapp.ui.components.AppTopBar
import com.cris.maderastepolinapp.ui.components.InfoRow

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    var shareWhatsApp by rememberSaveable { mutableStateOf(true) }
    var includeBreakdown by rememberSaveable { mutableStateOf(false) }
    var allowNegativeStock by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        AppTopBar(
            title = "Configuración",
            subtitle = "Preferencias del negocio y de la app",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SettingsCard(title = "Datos del negocio") {
                    InfoRow("Nombre", "Maderas Tepolín")
                    InfoRow("Teléfono", "555 000 0000")
                    InfoRow("Dirección", "Dirección de ejemplo")
                    InfoRow("Moneda", "MXN")
                    TextButton(onClick = {
                        onShowMessage("Edición de datos disponible en la versión final.")
                    }) {
                        Text("Editar datos")
                    }
                }
            }

            item {
                SettingsCard(title = "Nota de venta") {
                    SettingsSwitchRow(
                        title = "Compartir por WhatsApp",
                        subtitle = "Abrir el menú de Android al terminar una venta",
                        checked = shareWhatsApp,
                        onCheckedChange = { shareWhatsApp = it },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsSwitchRow(
                        title = "Incluir desglose",
                        subtitle = "Mostrar productos y cantidades en la nota",
                        checked = includeBreakdown,
                        onCheckedChange = { includeBreakdown = it },
                    )
                }
            }

            item {
                SettingsCard(title = "Inventario") {
                    SettingsSwitchRow(
                        title = "Permitir existencias negativas",
                        subtitle = "La versión final pedirá autorización para esta acción",
                        checked = allowNegativeStock,
                        onCheckedChange = { allowNegativeStock = it },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    InfoRow("Existencia mínima por defecto", "10 piezas")
                    InfoRow("Método de costo", "Costo promedio ponderado")
                }
            }

            item {
                SettingsCard(title = "Respaldo") {
                    OutlinedButton(
                        onClick = { onShowMessage("Respaldo de ejemplo generado (maqueta).") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Exportar respaldo")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { onShowMessage("Importación de respaldo disponible en la versión final.") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Importar respaldo")
                    }
                }
            }

            item {
                SettingsCard(title = "Acerca de") {
                    InfoRow("Aplicación", "Maderas Tepolín")
                    InfoRow("Versión", "0.1 · Maqueta")
                    Text(
                        text = "Diseñada para operación interna, con enfoque offline-first y sincronización futura.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
