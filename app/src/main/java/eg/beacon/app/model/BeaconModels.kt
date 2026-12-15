package eg.beacon.app.model

enum class Role(val label: String, val description: String) {
    RESIDENT("Resident", "Plan for your household and neighbors"),
    FARMER("Farmer", "Protect your field, crops, and livestock"),
    WORKER("Worker / supervisor", "Plan outdoor work and shaded breaks"),
    OPERATOR("Emergency operator", "Review priorities and demo resources")
}

enum class Region(val label: String) {
    EAST_QENA("East Qena"),
    WEST_QENA("West Qena"),
    BIR_ANBAR("Bir Anbar"),
    EL_DHAFERIYA("El-Dhaferiya"),
    EL_OWEIDAT("El-Oweidat"),
    EL_BRAHMA("El-Brahma"),
    EL_KALALEEN("El-Kalahin / El-Kalaleen"),
    EL_QALAA("El-Qalaa"),
    QIFT("Qift"),
    EL_SHEIKHIA("El-Sheikhia")
}

enum class Hazard(val label: String) {
    FLOOD("Flash-flood scenario"),
    HEAT("Heat-stress scenario")
}

data class HeatInputs(
    val airC: Double = 44.3,
    val relativeHumidity: Double = 20.0,
    val solarKwM2: Double = 0.45,
    val windMps: Double = 0.8
)

data class FloodInputs(
    val rainMm: Double = 24.7,
    val peakMmPerHour: Double = 6.2,
    val blockagePercent: Double = 30.0
)

data class FloodSnapshot(
    val currentRisk: Int,
    val peakRisk: Int,
    val depthMeters: Double = 0.75,
    val arrivalMin: Int = 50,
    val arrivalRangeMin: IntRange = 40..60,
    val routeKm: Double = 1.2,
    val walkMin: Int = 16
)

enum class HeatBand(val label: String) {
    MONITOR("Monitor"),
    ELEVATED("Elevated"),
    HIGH("High"),
    VERY_HIGH("Very high")
}

data class HeatSnapshot(
    val wbgtC: Double,
    val band: HeatBand,
    val illustrativeCasesPer10k: Double,
    val illustrativeWaterMlPerHour: Int
)
