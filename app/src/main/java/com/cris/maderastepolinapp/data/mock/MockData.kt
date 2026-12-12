package com.cris.maderastepolinapp.data.mock

/**
 * Datos exclusivos para la maqueta visual.
 * Los nombres son referencias del inventario real, pero precios, costos,
 * existencias, folios y movimientos son valores de ejemplo.
 */
data class Product(
    val id: Int,
    val code: String,
    val name: String,
    val category: String,
    val measure: String,
    val unit: String,
    val salePriceCents: Long,
    val costCents: Long,
    val stock: Int,
    val minStock: Int,
)

data class CartItem(
    val product: Product,
    val quantity: Int,
) {
    val subtotalCents: Long = product.salePriceCents * quantity
}

data class SaleRow(
    val folio: String,
    val time: String,
    val totalCents: Long,
    val paymentMethod: String,
    val customer: String,
)

data class MovementRow(
    val date: String,
    val product: String,
    val type: String,
    val quantity: String,
    val balance: String,
)

data class PurchaseRow(
    val folio: String,
    val supplier: String,
    val date: String,
    val totalCents: Long,
)

data class ExpenseRow(
    val concept: String,
    val category: String,
    val date: String,
    val amountCents: Long,
)

data class CustomerRow(
    val name: String,
    val phone: String,
    val purchases: Int,
)

data class UserRow(
    val name: String,
    val role: String,
    val active: Boolean,
)

object MockData {
    val products = listOf(
        Product(
            id = 1,
            code = "BAR-2X4X8",
            name = "Barrote 2x4x8",
            category = "Madera aserrada",
            measure = "2 x 4 x 8",
            unit = "Pieza",
            salePriceCents = 18_500,
            costCents = 12_000,
            stock = 72,
            minStock = 20,
        ),
        Product(
            id = 2,
            code = "TAB-1X10X8",
            name = "Tabla de pino 1x10x8",
            category = "Madera aserrada",
            measure = "1 x 10 x 8",
            unit = "Pieza",
            salePriceCents = 24_000,
            costCents = 16_500,
            stock = 48,
            minStock = 15,
        ),
        Product(
            id = 3,
            code = "TAB-2X10X20",
            name = "Tablón 2x10x20",
            category = "Madera aserrada",
            measure = "2 x 10 x 20",
            unit = "Pieza",
            salePriceCents = 62_000,
            costCents = 44_000,
            stock = 12,
            minStock = 5,
        ),
        Product(
            id = 4,
            code = "TRI-1-2",
            name = "Triplay 1/2",
            category = "Paneles",
            measure = "4 x 8",
            unit = "Hoja",
            salePriceCents = 54_000,
            costCents = 41_000,
            stock = 8,
            minStock = 10,
        ),
        Product(
            id = 5,
            code = "YES-1-4",
            name = "Hoja de yeso 1/4",
            category = "Construcción",
            measure = "4 x 8",
            unit = "Hoja",
            salePriceCents = 21_000,
            costCents = 15_000,
            stock = 24,
            minStock = 10,
        ),
        Product(
            id = 6,
            code = "POL-35X35X8",
            name = "Polín 3.5x3.5x8",
            category = "Madera aserrada",
            measure = "3.5 x 3.5 x 8",
            unit = "Pieza",
            salePriceCents = 19_500,
            costCents = 13_000,
            stock = 6,
            minStock = 8,
        ),
    )

    val categories: List<String> = listOf("Todos") + products.map { it.category }.distinct()

    val lowStockProducts: List<Product>
        get() = products.filter { it.stock <= it.minStock }

    val recentSales = listOf(
        SaleRow("TEP-2026-000124", "10:32", 125_000, "Efectivo", "Mostrador"),
        SaleRow("TEP-2026-000123", "09:48", 86_000, "Transferencia", "Cliente de ejemplo"),
        SaleRow("TEP-2026-000122", "09:15", 240_000, "Tarjeta", "Mostrador"),
    )

    val movements = listOf(
        MovementRow("Hoy 10:32", "Barrote 2x4x8", "Venta", "-4 pzas", "72 pzas"),
        MovementRow("Hoy 09:20", "Triplay 1/2", "Entrada", "+10 hojas", "8 hojas"),
        MovementRow("Ayer 17:40", "Tabla de pino 1x10x8", "Venta", "-6 pzas", "48 pzas"),
        MovementRow("Ayer 16:05", "Polín 3.5x3.5x8", "Venta", "-2 pzas", "6 pzas"),
    )

    val purchases = listOf(
        PurchaseRow("COM-2026-000031", "Proveedor de ejemplo", "Hoy", 480_000),
        PurchaseRow("COM-2026-000030", "Proveedor de ejemplo", "Ayer", 325_000),
    )

    val expenses = listOf(
        ExpenseRow("Gasolina", "Transporte", "Hoy", 45_000),
        ExpenseRow("Servicio de luz", "Servicios", "Ayer", 82_000),
        ExpenseRow("Mantenimiento de camioneta", "Mantenimiento", "Ayer", 150_000),
        ExpenseRow("Comida de personal", "Comidas", "Lunes", 38_000),
    )

    val customers = listOf(
        CustomerRow("Cliente de ejemplo 1", "555 000 0000", 12),
        CustomerRow("Cliente de ejemplo 2", "555 000 0000", 7),
        CustomerRow("Cliente de ejemplo 3", "555 000 0000", 4),
    )

    val users = listOf(
        UserRow("Administrador", "Administrador", true),
        UserRow("Vendedor de ejemplo", "Vendedor", true),
        UserRow("Auxiliar de ejemplo", "Inventario", false),
    )

    const val salesTodayCents = 1_248_000L
    const val profitTodayCents = 315_000L
    const val expensesTodayCents = 82_000L
    const val netTodayCents = 233_000L
    const val totalInventoryValueCents = 4_850_000L
    const val monthSalesCents = 8_940_000L
    const val monthExpensesCents = 1_420_000L

    val weeklySales = listOf(65, 82, 48, 95, 74, 110, 88)
    val weeklyLabels = listOf("L", "M", "M", "J", "V", "S", "D")
    val topProducts = products.take(4).map { it.name }
}
