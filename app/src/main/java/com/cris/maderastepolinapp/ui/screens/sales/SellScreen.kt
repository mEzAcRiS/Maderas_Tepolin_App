@file:OptIn(ExperimentalMaterial3Api::class)

package com.cris.maderastepolinapp.ui.screens.sales

import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cris.maderastepolinapp.data.mock.CartItem
import com.cris.maderastepolinapp.data.mock.MockData
import com.cris.maderastepolinapp.data.mock.Product
import com.cris.maderastepolinapp.ui.components.AppTopBar
import com.cris.maderastepolinapp.ui.components.BrandFilterChip
import com.cris.maderastepolinapp.ui.components.EmptyState
import com.cris.maderastepolinapp.ui.components.ProductRow
import com.cris.maderastepolinapp.ui.theme.MaderasTepolinTheme
import com.cris.maderastepolinapp.util.formatMoney

@Composable
fun SellScreen() {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("Todos") }
    var cart by remember { mutableStateOf(emptyList<CartItem>()) }
    var showCartSheet by remember { mutableStateOf(false) }
    var showPaymentSheet by remember { mutableStateOf(false) }
    var showSuccessSheet by remember { mutableStateOf(false) }
    var lastSaleFolio by rememberSaveable { mutableStateOf("") }
    var lastSaleTotal by rememberSaveable { mutableStateOf(0L) }
    var lastSalePayment by rememberSaveable { mutableStateOf("") }
    var lastSaleCustomer by rememberSaveable { mutableStateOf("") }

    val filteredProducts = remember(query, selectedCategory) {
        MockData.products.filter { product ->
            val matchesCategory = selectedCategory == "Todos" || product.category == selectedCategory
            val matchesQuery = query.isBlank() ||
                product.name.contains(query, ignoreCase = true) ||
                product.code.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }

    val cartCount = cart.sumOf { it.quantity }
    val cartTotal = cart.sumOf { it.subtotalCents }

    fun addToCart(product: Product) {
        cart = if (cart.any { it.product.id == product.id }) {
            cart.map { item ->
                if (item.product.id == product.id) {
                    item.copy(quantity = item.quantity + 1)
                } else {
                    item
                }
            }
        } else {
            cart + CartItem(product = product, quantity = 1)
        }
    }

    fun updateQuantity(productId: Int, delta: Int) {
        cart = cart.mapNotNull { item ->
            if (item.product.id == productId) {
                val nextQuantity = item.quantity + delta
                if (nextQuantity <= 0) null else item.copy(quantity = nextQuantity)
            } else {
                item
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        AppTopBar(
            title = "Vender",
            subtitle = "Busca un producto y agrégalo al carrito",
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            placeholder = { Text("Buscar por nombre o código") },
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

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(MockData.categories) { category ->
                BrandFilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category) },
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (filteredProducts.isEmpty()) {
            EmptyState(
                title = "Sin resultados",
                message = "Prueba con otro nombre, código o categoría.",
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filteredProducts, key = { it.id }) { product ->
                    ProductRow(
                        product = product,
                        trailing = {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondary,
                            ) {
                                IconButton(onClick = { addToCart(product) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = "Agregar ${product.name}",
                                        tint = MaterialTheme.colorScheme.onSecondary,
                                    )
                                }
                            }
                        },
                    )
                }
            }
        }

        CartBar(
            count = cartCount,
            totalCents = cartTotal,
            enabled = cart.isNotEmpty(),
            onReview = { showCartSheet = true },
        )
    }

    if (showCartSheet) {
        CartSheet(
            cart = cart,
            totalCents = cartTotal,
            onDismiss = { showCartSheet = false },
            onUpdateQuantity = ::updateQuantity,
            onCheckout = {
                showCartSheet = false
                showPaymentSheet = true
            },
        )
    }

    if (showPaymentSheet) {
        PaymentSheet(
            totalCents = cartTotal,
            onDismiss = { showPaymentSheet = false },
            onConfirm = { paymentMethod, customer ->
                lastSaleFolio = "TEP-2026-000125"
                lastSaleTotal = cartTotal
                lastSalePayment = paymentMethod
                lastSaleCustomer = customer
                cart = emptyList()
                showPaymentSheet = false
                showSuccessSheet = true
            },
        )
    }

    if (showSuccessSheet) {
        SuccessSheet(
            folio = lastSaleFolio,
            totalCents = lastSaleTotal,
            paymentMethod = lastSalePayment,
            customer = lastSaleCustomer,
            onDismiss = { showSuccessSheet = false },
        )
    }
}

@Composable
private fun CartBar(
    count: Int,
    totalCents: Long,
    enabled: Boolean,
    onReview: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (count == 1) "1 artículo" else "$count artículos",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatMoney(totalCents),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Button(
                onClick = onReview,
                enabled = enabled,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp),
            ) {
                Text("Ver carrito")
            }
        }
    }
}

@Composable
private fun CartSheet(
    cart: List<CartItem>,
    totalCents: Long,
    onDismiss: () -> Unit,
    onUpdateQuantity: (Int, Int) -> Unit,
    onCheckout: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
        ) {
            Text(
                text = "Carrito",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "Revisa las cantidades antes de cobrar.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))

            if (cart.isEmpty()) {
                EmptyState(
                    title = "El carrito está vacío",
                    message = "Agrega productos desde la lista de Vender.",
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(cart, key = { it.product.id }) { item ->
                        CartItemRow(
                            item = item,
                            onDecrease = { onUpdateQuantity(item.product.id, -1) },
                            onIncrease = { onUpdateQuantity(item.product.id, 1) },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Total",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = formatMoney(totalCents),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onCheckout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Continuar al pago")
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatMoney(item.subtotalCents),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDecrease) {
                Text(text = "−", style = MaterialTheme.typography.titleLarge)
            }
            Text(
                text = item.quantity.toString(),
                style = MaterialTheme.typography.titleMedium,
            )
            IconButton(onClick = onIncrease) {
                Text(text = "+", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@Composable
private fun PaymentSheet(
    totalCents: Long,
    onDismiss: () -> Unit,
    onConfirm: (paymentMethod: String, customer: String) -> Unit,
) {
    var paymentMethod by rememberSaveable { mutableStateOf("Efectivo") }
    var customer by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }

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
                text = "Cobrar venta",
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Total a cobrar",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = formatMoney(totalCents),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Método de pago",
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Efectivo", "Tarjeta", "Transferencia").forEach { method ->
                    BrandFilterChip(
                        selected = paymentMethod == method,
                        onClick = { paymentMethod = method },
                        label = { Text(method) },
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = customer,
                onValueChange = { customer = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Cliente (opcional)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nota (opcional)") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { onConfirm(paymentMethod, customer.ifBlank { "Mostrador" }) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Confirmar venta")
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Maqueta: la venta no se guarda todavía en la base de datos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SuccessSheet(
    folio: String,
    totalCents: Long,
    paymentMethod: String,
    customer: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val brandColors = MaderasTepolinTheme.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = brandColors.successContainer,
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(14.dp)
                        .size(30.dp),
                    tint = brandColors.success,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Venta registrada",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Folio $folio",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = formatMoney(totalCents),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "$paymentMethod · $customer",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    shareSaleNote(
                        context = context,
                        folio = folio,
                        totalCents = totalCents,
                        paymentMethod = paymentMethod,
                        customer = customer,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Compartir por WhatsApp")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Nueva venta")
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "La nota se comparte como texto desde el menú de Android.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun shareSaleNote(
    context: Context,
    folio: String,
    totalCents: Long,
    paymentMethod: String,
    customer: String,
) {
    val note = buildString {
        appendLine("MADERAS TEPOLIN")
        appendLine("Nota de venta")
        appendLine("Folio: $folio")
        appendLine("Cliente: $customer")
        appendLine("Método de pago: $paymentMethod")
        appendLine("Total: ${formatMoney(totalCents)}")
        appendLine()
        append("Gracias por su compra.")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, note)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Compartir nota de venta"))
    }
}
