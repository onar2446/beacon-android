package eg.beacon.app.domain

import eg.beacon.app.model.HeatBand
import eg.beacon.app.model.HeatInputs
import eg.beacon.app.model.HeatSnapshot
import kotlin.math.roundToInt

/**
 * Ono et al. (2014) regression documented by Japan's Ministry of the Environment.
 * Inputs are demo meteorological values; the estimate is not a globe-thermometer measurement.
 */
object WbgtEstimate {
    fun calculate(
        airC: Double,
        relativeHumidity: Double,
        solarKwM2: Double,
        windMps: Double
    ): Double {
        require(airC.isFinite() && airC in 15.0..55.0) { "airC must be between 15 and 55 °C" }
        require(relativeHumidity.isFinite() && relativeHumidity in 5.0..100.0) { "relativeHumidity must be between 5 and 100%" }
        require(solarKwM2.isFinite() && solarKwM2 in 0.0..1.2) { "solarKwM2 must be between 0 and 1.2 kW/m²" }
        require(windMps.isFinite() && windMps in 0.0..15.0) { "windMps must be between 0 and 15 m/s" }

        return 0.735 * airC +
            0.0374 * relativeHumidity +
            0.00292 * airC * relativeHumidity +
            7.619 * solarKwM2 -
            4.557 * solarKwM2 * solarKwM2 -
            0.0572 * windMps -
            4.064
    }

    fun from(inputs: HeatInputs): HeatSnapshot {
        val wbgt = calculate(
            airC = inputs.airC,
            relativeHumidity = inputs.relativeHumidity,
            solarKwM2 = inputs.solarKwM2,
            windMps = inputs.windMps
        )
        val band = when {
            wbgt < 25.0 -> HeatBand.MONITOR
            wbgt < 28.0 -> HeatBand.ELEVATED
            wbgt < 31.0 -> HeatBand.HIGH
            else -> HeatBand.VERY_HIGH
        }
        val demoSeverity = ((wbgt - 25.0) / 9.3).coerceIn(0.0, 1.0)
        return HeatSnapshot(
            wbgtC = wbgt,
            band = band,
            illustrativeCasesPer10k = (demoSeverity * 4.1).coerceAtMost(4.1),
            illustrativeWaterMlPerHour = (600.0 + demoSeverity * 350.0).roundToInt()
        )
    }
}
