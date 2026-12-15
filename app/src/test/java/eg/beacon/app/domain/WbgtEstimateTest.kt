package eg.beacon.app.domain

import eg.beacon.app.model.HeatBand
import eg.beacon.app.model.HeatInputs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WbgtEstimateTest {
    @Test
    fun defaultQenaDemoInputsMatchPublishedEquationEstimate() {
        val actual = WbgtEstimate.calculate(44.3, 20.0, 0.45, 0.8)
        assertEquals(34.2916, actual, 0.001)
    }

    @Test
    fun defaultHeatSnapshotCarriesExplicitDemoOutputs() {
        val snapshot = WbgtEstimate.from(HeatInputs())
        assertEquals(34.3, snapshot.wbgtC, 0.1)
        assertEquals(HeatBand.VERY_HIGH, snapshot.band)
        assertEquals(4.1, snapshot.illustrativeCasesPer10k, 0.01)
        assertEquals(950, snapshot.illustrativeWaterMlPerHour)
    }

    @Test
    fun boundedInputsProduceFiniteEstimate() {
        val estimate = WbgtEstimate.calculate(55.0, 100.0, 1.2, 0.0)
        assertTrue(estimate.isFinite())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsHumidityOutsidePublishedInputRange() {
        WbgtEstimate.calculate(30.0, 0.0, 0.4, 1.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonFiniteInput() {
        WbgtEstimate.calculate(Double.NaN, 30.0, 0.4, 1.0)
    }
}
