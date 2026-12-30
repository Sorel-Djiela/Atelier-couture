package com.soreld.atelier.domain

import java.text.Normalizer

private val ACCENTS = Regex("\\p{Mn}+")
private val SPACES = Regex("\\s+")

/** Minuscules, sans accents : « Éléonore » se trouve en tapant « eleo ». */
fun searchKey(vararg parts: String): String =
    Normalizer.normalize(parts.joinToString(" "), Normalizer.Form.NFD)
        .replace(ACCENTS, "")
        .lowercase()
        .replace(SPACES, " ")
        .trim()

fun digitsOnly(phone: String): String = phone.filter { it in '0'..'9' }
