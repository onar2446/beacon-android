package eg.beacon.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FloodDemoTest {
    @Test
    fun documentedDemoInputsRetainTheScenarioPeak() {
        assertEquals(77, FloodDemo.calculatePeakRisk(24.7, 6.2, 30.0))
    }

    @Test
    fun increasingDemoInputsDoesNotLowerPeakRisk() {
        val baseline = FloodDemo.calculatePeakRisk(24.7, 6.2, 30.0)
        val higher = FloodDemo.calculatePeakRisk(30.0, 8.0, 50.0)
        assertTrue(higher > baseline)
    }

    @Test
    fun extremeInputsStayInsideDisplayRange() {
        assertEquals(100, FloodDemo.calculatePeakRisk(60.0, 20.0, 100.0))
        assertTrue(FloodDemo.calculatePeakRisk(0.0, 0.0, 0.0) in 0..100)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsRainBeyondSimulatorRange() {
        FloodDemo.calculatePeakRisk(61.0, 6.2, 30.0)
    }
}
