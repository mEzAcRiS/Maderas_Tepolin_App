package com.cris.maderastepolinapp.ui.screens.help

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cris.maderastepolinapp.ui.components.AppTopBar

@Composable
fun HelpScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        AppTopBar(
            title = "Respaldo y ayuda",
            subtitle = "Soporte y protección de datos",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                HelpCard(
                    title = "Exportar respaldo",
                    description = "Genera un archivo con la información del negocio para conservarlo fuera del teléfono.",
                    actionLabel = "Exportar",
                    onAction = { onShowMessage("Respaldo de ejemplo generado (maqueta).") },
                )
            }
            item {
                HelpCard(
                    title = "Importar respaldo",
                    description = "Restaura una copia de seguridad en caso de cambiar de dispositivo.",
                    actionLabel = "Importar",
                    onAction = { onShowMessage("Importación disponible en la versión final.") },
                )
            }
            item {
                HelpCard(
                    title = "Preguntas frecuentes",
                    description = "Cómo registrar ventas, compras, gastos y consultar reportes.",
                    actionLabel = "Ver ayuda",
                    onAction = { onShowMessage("Centro de ayuda disponible en la versión final.") },
                )
            }
            item {
                HelpCard(
                    title = "Contacto de soporte",
                    description = "Reporta problemas o solicita cambios para la siguiente etapa.",
                    actionLabel = "Contactar",
                    onAction = { onShowMessage("Contacto de soporte disponible en la versión final.") },
                )
            }
        }
    }
}

@Composable
private fun HelpCard(
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(actionLabel)
            }
        }
    }
}
