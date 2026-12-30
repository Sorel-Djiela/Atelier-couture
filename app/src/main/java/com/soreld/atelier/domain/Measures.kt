package com.soreld.atelier.domain

/** Liste proposée à la création d'un client. À valider avec de vrais couturiers. */
val DEFAULT_MEASURES = listOf(
    "Cou", "Épaule", "Poitrine", "Dos", "Long Manche", "Tour de Manche", "Poignet",
    "Long Taille", "Tour Taille", "Pinces", "Ceinture", "Bassin", "Long Camisole",
    "Long Chemise", "Long Robe", "Long Jupe", "Long Pantalon", "Tour Cuisse",
    "Tour Genou", "Bas",
)

/** Accepte « 42,5 » comme « 42.5 » et arrondit à une décimale. */
fun parseCentimeters(input: String): Double? {
    val value = input.trim().replace(',', '.').toDoubleOrNull() ?: return null
    if (!value.isFinite() || value <= 0) return null
    return kotlin.math.round(value * 10) / 10
}

/** Valeur suspecte : on avertit, on ne bloque pas. */
fun isUnusualMeasure(cm: Double): Boolean = cm < 1.0 || cm > 300.0
