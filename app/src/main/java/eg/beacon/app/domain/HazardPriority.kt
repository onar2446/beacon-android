package eg.beacon.app.domain

import eg.beacon.app.model.Hazard

object HazardPriority {
    fun select(floodMinutes: Int, heatMinutes: Int): Set<Hazard> {
        val flood = floodMinutes.coerceAtLeast(0)
        val heat = heatMinutes.coerceAtLeast(0)
        return when {
            flood < heat -> setOf(Hazard.FLOOD)
            heat < flood -> setOf(Hazard.HEAT)
            else -> setOf(Hazard.FLOOD, Hazard.HEAT)
        }
    }

}
