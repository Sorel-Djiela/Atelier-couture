package com.soreld.atelier.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainRulesTest {

    @Test
    fun `toutes les paires de statuts respectent le tableau`() {
        val allowed = setOf(
            "DEVIS>EN_COURS", "DEVIS>ANNULEE",
            "EN_COURS>ESSAYAGE", "EN_COURS>PRETE", "EN_COURS>ANNULEE",
            "ESSAYAGE>RETOUCHES", "ESSAYAGE>PRETE",
            "RETOUCHES>ESSAYAGE", "RETOUCHES>PRETE",
            "PRETE>LIVREE",
        )
        for (from in OrderStatus.entries) for (to in OrderStatus.entries) {
            val result = checkTransition(from, to, hasFittingDate = true, alterationCount = 1)
            assertEquals("$from>$to", "$from>$to" in allowed, result == Transition.Allowed)
        }
    }

    @Test
    fun `essayage et retouches ont des conditions`() {
        assertEquals(
            Transition.Refused(Transition.Reason.FITTING_DATE_REQUIRED),
            checkTransition(OrderStatus.EN_COURS, OrderStatus.ESSAYAGE),
        )
        assertEquals(
            Transition.Refused(Transition.Reason.ALTERATION_REQUIRED),
            checkTransition(OrderStatus.ESSAYAGE, OrderStatus.RETOUCHES),
        )
        assertEquals(
            Transition.NeedsConfirmation,
            checkTransition(OrderStatus.RETOUCHES, OrderStatus.PRETE, pendingAlterations = 2),
        )
    }

    @Test
    fun `estimation avec supplements`() {
        val items = listOf(
            PricedItem(PriceRange(5_000, 8_000), listOf(1_000)),
            PricedItem(PriceRange(10_000, 15_000)),
        )
        assertEquals(PriceRange(16_000, 24_000), estimate(items))
        assertNull(estimate(items + PricedItem(base = null)))
        assertNull(estimate(emptyList()))
    }

    @Test
    fun `solde et archivage`() {
        assertEquals(5_000L, balance(15_000, listOf(5_000, 5_000)))
        assertEquals(-1_000L, balance(4_000, listOf(5_000)))
        assertNull(balance(null, listOf(5_000)))
        assertTrue(shouldArchive(OrderStatus.LIVREE, 0))
        assertTrue(!shouldArchive(OrderStatus.LIVREE, 500))
        assertTrue(shouldArchive(OrderStatus.ANNULEE, 500))
    }

    @Test
    fun `formatage des montants`() {
        assertEquals("0 FCFA", formatFcfa(0))
        assertEquals("1 250 000 FCFA", formatFcfa(1_250_000))
        assertEquals("-1 000 FCFA", formatFcfa(-1_000))
    }

    @Test
    fun `saisie des mesures`() {
        assertEquals(42.5, parseCentimeters(" 42,5 ")!!, 0.0)
        assertNull(parseCentimeters("abc"))
        assertNull(parseCentimeters("-3"))
        assertTrue(isUnusualMeasure(301.0))
        assertEquals(20, DEFAULT_MEASURES.distinct().size)
    }

    @Test
    fun `recherche sans accents ni casse`() {
        assertEquals("ngo eleonore", searchKey("  Ngo ", "Éléonore"))
        assertEquals("237699001122", digitsOnly("+237 6 99 00 11 22"))
    }
}
