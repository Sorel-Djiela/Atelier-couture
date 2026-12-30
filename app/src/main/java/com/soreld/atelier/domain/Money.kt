package com.soreld.atelier.domain

/*
 * Les montants sont des entiers en FCFA : pas de centimes, donc pas d'erreur d'arrondi.
 */

data class PriceRange(val min: Long, val max: Long)

data class PricedItem(val base: PriceRange?, val extras: List<Long> = emptyList())

/** Renvoie null si un article n'a pas de tarif : mieux vaut aucune estimation qu'une fausse. */
fun estimate(items: List<PricedItem>): PriceRange? {
    if (items.isEmpty() || items.any { it.base == null }) return null
    var min = 0L
    var max = 0L
    for (item in items) {
        val base = item.base ?: return null
        min += base.min + item.extras.sum()
        max += base.max + item.extras.sum()
    }
    return PriceRange(min, max)
}

/** Négatif = trop-perçu. null = prix pas encore fixé. */
fun balance(agreedPrice: Long?, payments: List<Long>): Long? =
    agreedPrice?.let { it - payments.sum() }

fun shouldArchive(status: OrderStatus, balance: Long?): Boolean = when (status) {
    OrderStatus.ANNULEE -> true
    OrderStatus.LIVREE -> balance != null && balance <= 0
    else -> false
}

fun formatFcfa(amount: Long): String {
    val digits = kotlin.math.abs(amount).toString()
    val grouped = digits.reversed().chunked(3).joinToString(" ").reversed()
    return (if (amount < 0) "-" else "") + grouped + " FCFA"
}
