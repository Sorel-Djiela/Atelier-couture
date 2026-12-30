package com.soreld.atelier.domain

/** Cycle de vie d'une commande (section 3 du cahier des charges). */
enum class OrderStatus {
    DEVIS, EN_COURS, ESSAYAGE, RETOUCHES, PRETE, LIVREE, ANNULEE;

    val nextStatuses: Set<OrderStatus>
        get() = when (this) {
            DEVIS -> setOf(EN_COURS, ANNULEE)
            EN_COURS -> setOf(ESSAYAGE, PRETE, ANNULEE)
            ESSAYAGE -> setOf(RETOUCHES, PRETE)
            RETOUCHES -> setOf(ESSAYAGE, PRETE)
            PRETE -> setOf(LIVREE)
            LIVREE, ANNULEE -> emptySet()
        }
}

sealed interface Transition {
    data object Allowed : Transition
    /** Possible, mais l'interface doit demander confirmation. */
    data object NeedsConfirmation : Transition
    data class Refused(val reason: Reason) : Transition

    enum class Reason { NOT_REACHABLE, FITTING_DATE_REQUIRED, ALTERATION_REQUIRED }
}

fun checkTransition(
    from: OrderStatus,
    to: OrderStatus,
    hasFittingDate: Boolean = false,
    alterationCount: Int = 0,
    pendingAlterations: Int = 0,
): Transition = when {
    to !in from.nextStatuses -> Transition.Refused(Transition.Reason.NOT_REACHABLE)
    to == OrderStatus.ESSAYAGE && !hasFittingDate ->
        Transition.Refused(Transition.Reason.FITTING_DATE_REQUIRED)
    to == OrderStatus.RETOUCHES && alterationCount == 0 ->
        Transition.Refused(Transition.Reason.ALTERATION_REQUIRED)
    to == OrderStatus.PRETE && pendingAlterations > 0 -> Transition.NeedsConfirmation
    else -> Transition.Allowed
}
