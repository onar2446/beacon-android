package eg.beacon.app.domain

import eg.beacon.app.model.FloodInputs
import eg.beacon.app.model.FloodSnapshot
import kotlin.math.roundToInt

/** Scenario-only interpolation around the example values; not a hydrological forecast. */
object FloodDemo {
    fun calculatePeakRisk(rainMm: Double, peakMmPerHour: Double, blockagePercent: Double): Int {
        require(rainMm.isFinite() && rainMm in 0.0..60.0)
        require(peakMmPerHour.isFinite() && peakMmPerHour in 0.0..20.0)
        require(blockagePercent.isFinite() && blockagePercent in 0.0..100.0)

        return (77.0 +
            (rainMm - 24.7) * 0.65 +
            (peakMmPerHour - 6.2) * 1.4 +
            (blockagePercent - 30.0) * 0.08)
            .roundToInt()
            .coerceIn(0, 100)
    }

    fun from(inputs: FloodInputs): FloodSnapshot = FloodSnapshot(
        currentRisk = 38,
        peakRisk = calculatePeakRisk(inputs.rainMm, inputs.peakMmPerHour, inputs.blockagePercent)
    )
}
