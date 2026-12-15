package eg.beacon.app.domain

import eg.beacon.app.model.Hazard
import org.junit.Assert.assertEquals
import org.junit.Test

class HazardPriorityTest {
    @Test
    fun earlierFloodOnsetWins() {
        assertEquals(setOf(Hazard.FLOOD), HazardPriority.select(40, 60))
    }

    @Test
    fun earlierHeatOnsetWins() {
        assertEquals(setOf(Hazard.HEAT), HazardPriority.select(60, 40))
    }

    @Test
    fun equalOnsetsShowBothWithoutComparingIndexScales() {
        assertEquals(setOf(Hazard.FLOOD, Hazard.HEAT), HazardPriority.select(40, 40))
    }

    @Test
    fun pastOnsetIsTreatedAsActiveNow() {
        assertEquals(setOf(Hazard.FLOOD, Hazard.HEAT), HazardPriority.select(-5, 0))
    }
}
