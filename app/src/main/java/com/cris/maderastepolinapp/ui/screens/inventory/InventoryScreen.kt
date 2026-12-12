@file:OptIn(ExperimentalMaterial3Api::class)

package com.cris.maderastepolinapp.ui.screens.inventory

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cris.maderastepolinapp.data.mock.MockData
import com.cris.maderastepolinapp.data.mock.MovementRow
import com.cris.maderastepolinapp.data.mock.Product
import com.cris.maderastepolinapp.data.mock.PurchaseRow
import com.cris.maderastepolinapp.ui.components.AppTopBar
import com.cris.maderastepolinapp.ui.components.EmptyState
import com.cris.maderastepolinapp.ui.components.InfoRow
import com.cris.maderastepolinapp.ui.components.ProductRow
import com.cris.maderastepolinapp.ui.theme.BlancoPuro
import com.cris.maderastepolinapp.ui.theme.MaderasTepolinTheme
import com.cris.maderastepolinapp.util.formatMoney
import com.cris.maderastepolinapp.util.formatQuantity

private val tabs = listOf("Productos", "Bajos", "Movimientos", "Compras")

@Composable
fun InventoryScreen(onShowMessage: (String) -> Unit) {
    var selectedTab by rememberSaveable { mutableStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var detailProduct by remember { mutableStateOf<Product?>(null) }
    var formProduct by remember { mutableStateOf<Product?>(null) }
    var showProductForm by remember { mutableStateOf(false) }
    var showPurchaseForm by remember { mutableStateOf(false) }

    val sourceProducts = if (selectedTab == 1) {
        MockData.lowStockProducts
    } else {
        MockData.products
    }
    val visibleProducts = remember(selectedTab, query) {
        sourceProducts.filter { product ->
            query.isBlank() ||
                product.name.contains(query, ignoreCase = true) ||
                product.code.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        AppTopBar(
            title = "Inventario",
            subtitle = "Productos, existencias, movimientos y compras",
            actions = {
                TextButton(onClick = { showPurchaseForm = true }) {
                    Text("Entrada", color = BlancoPuro)
                }
            },
        )

        if (selectedTab <= 1) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text("Buscar producto o código") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(8.dp))
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) },
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0, 1 -> ProductList(
                    products = visibleProducts,
                    onProductClick = { detailProduct = it },
                    onEdit = {
                        formProduct = it
                        showProductForm = true
                    },
                )

                2 -> MovementList()

                else -> PurchaseList(onNewPurchase = { showPurchaseForm = true })
            }

            if (selectedTab != 2) {
                ExtendedFloatingActionButton(
                    onClick = {
                        if (selectedTab == 3) {
                            showPurchaseForm = true
                        } else {
                            formProduct = null
                            showProductForm = true
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(if (selectedTab == 3) "Registrar entrada" else "Nuevo producto") },
                )
            }
        }
    }

    detailProduct?.let { product ->
        ProductDetailSheet(
            product = product,
            onDismiss = { detailProduct = null },
            onEdit = {
                detailProduct = null
                formProduct = product
                showProductForm = true
            },
        )
    }

    if (showProductForm) {
        ProductFormSheet(
            product = formProduct,
            onDismiss = {
                showProductForm = false
                formProduct = null
            },
            onSave = {
                showProductForm = false
                formProduct = null
                onShowMessage("Producto de ejemplo guardado (maqueta).")
            },
        )
    }

    if (showPurchaseForm) {
        PurchaseEntrySheet(
            onDismiss = { showPurchaseForm = false },
            onSave = {
                showPurchaseForm = false
                onShowMessage("Entrada de ejemplo guardada (maqueta).")
            },
        )
    }
}

@Composable
private fun ProductList(
    products: List<Product>,
    onProductClick: (Product) -> Unit,
    onEdit: (Product) -> Unit,
) {
    if (products.isEmpty()) {
        EmptyState(
            title = "Sin productos",
            message = "No hay productos que coincidan con la búsqueda.",
            modifier = Modifier.fillMaxSize(),
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Existencias de ejemplo",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = "${MockData.products.size} productos · ${MockData.lowStockProducts.size} con existencia baja",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        )
                    }
                    Text(
                        text = formatMoney(MockData.totalInventoryValueCents),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        items(products, key = { it.id }) { product ->
            ProductRow(
                product = product,
                onClick = { onProductClick(product) },
                trailing = {
                    IconButton(onClick = { onEdit(product) }) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Editar ${product.name}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun MovementList() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = "Los movimientos son de ejemplo. En la versión final serán inmutables y generarán un historial auditable.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(MockData.movements) { movement ->
            MovementCard(movement)
        }
    }
}

@Composable
private fun MovementCard(movement: MovementRow) {
    val isEntry = movement.type == "Entrada"
    val brandColors = MaderasTepolinTheme.colors

    Card(
        modifier = Modifier.fillMaxWidth(),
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
                    text = movement.product,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${movement.date} · ${movement.type}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = movement.quantity,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isEntry) {
                        brandColors.success
                    } else {
                        brandColors.accentText
                    },
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Saldo: ${movement.balance}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PurchaseList(onNewPurchase: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Compras y entradas",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Registra entradas de proveedor para actualizar existencias y costo promedio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = onNewPurchase) {
                        Text("Registrar entrada")
                    }
                }
            }
        }
        items(MockData.purchases) { purchase ->
            PurchaseCard(purchase)
        }
    }
}

@Composable
private fun PurchaseCard(purchase: PurchaseRow) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                    text = purchase.folio,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = "${purchase.supplier} · ${purchase.date}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = formatMoney(purchase.totalCents),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ProductDetailSheet(
    product: Product,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
        ) {
            Text(
                text = product.name,
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "Código ${product.code}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            InfoRow("Categoría", product.category)
            InfoRow("Medida", product.measure)
            InfoRow("Existencia", formatQuantity(product.stock, product.unit))
            InfoRow("Existencia mínima", formatQuantity(product.minStock, product.unit))
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            InfoRow("Precio de venta", formatMoney(product.salePriceCents))
            InfoRow("Costo promedio", formatMoney(product.costCents))
            InfoRow("Valor en inventario", formatMoney(product.costCents * product.stock))
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Los importes son de ejemplo para esta maqueta.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Cerrar")
                }
                Button(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Editar")
                }
            }
        }
    }
}

@Composable
private fun ProductFormSheet(
    product: Product?,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
) {
    var name by rememberSaveable(product?.id) { mutableStateOf(product?.name.orEmpty()) }
    var code by rememberSaveable(product?.id) { mutableStateOf(product?.code.orEmpty()) }
    var category by rememberSaveable(product?.id) { mutableStateOf(product?.category.orEmpty()) }
    var measure by rememberSaveable(product?.id) { mutableStateOf(product?.measure.orEmpty()) }
    var unit by rememberSaveable(product?.id) { mutableStateOf(product?.unit.orEmpty()) }
    var price by rememberSaveable(product?.id) {
        mutableStateOf(if (product == null) "" else (product.salePriceCents / 100.0).toString())
    }
    var cost by rememberSaveable(product?.id) {
        mutableStateOf(if (product == null) "" else (product.costCents / 100.0).toString())
    }
    var minStock by rememberSaveable(product?.id) { mutableStateOf(product?.minStock?.toString().orEmpty()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
        ) {
            Text(
                text = if (product == null) "Nuevo producto" else "Editar producto",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "Maqueta: los datos no se guardan todavía.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nombre") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Código") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Categoría") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = measure,
                    onValueChange = { measure = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Medida") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Unidad") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = minStock,
                    onValueChange = { minStock = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Mínimo") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Precio venta") },
                    singleLine = true,
                    prefix = { Text("\$") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = cost,
                    onValueChange = { cost = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Costo") },
                    singleLine = true,
                    prefix = { Text("$") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                )
            }
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Guardar producto")
            }
        }
    }
}

@Composable
private fun PurchaseEntrySheet(
    onDismiss: () -> Unit,
    onSave: () -> Unit,
) {
    var productName by rememberSaveable { mutableStateOf("Barrote 2x4x8") }
    var quantity by rememberSaveable { mutableStateOf("1") }
    var unitCost by rememberSaveable { mutableStateOf("") }
    var supplier by rememberSaveable { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
        ) {
            Text(
                text = "Registrar entrada",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "Maqueta: la entrada no actualiza existencias reales.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Producto") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Cantidad") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = unitCost,
                    onValueChange = { unitCost = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Costo unitario") },
                    singleLine = true,
                    prefix = { Text("$") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = supplier,
                onValueChange = { supplier = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Proveedor") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Guardar entrada")
            }
        }
    }
}
