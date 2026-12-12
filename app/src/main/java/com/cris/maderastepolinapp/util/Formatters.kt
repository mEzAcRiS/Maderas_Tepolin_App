package com.cris.maderastepolinapp.util

import java.util.Locale

fun formatMoney(cents: Long): String =
    String.format(Locale.US, "\$%,.2f", cents / 100.0)

fun formatQuantity(value: Int, unit: String): String {
    val label = unit.lowercase()
    return "$value ${if (value == 1) label else label + "s"}"
}
