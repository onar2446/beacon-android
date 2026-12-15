package eg.beacon.app.data

import eg.beacon.app.model.FloodInputs
import eg.beacon.app.model.HeatInputs
import eg.beacon.app.model.Region
import eg.beacon.app.model.Role

object DemoData {
    val roles = Role.entries.toList()
    val regions = Region.entries.toList()
    val defaultFloodInputs = FloodInputs()
    val defaultHeatInputs = HeatInputs()

    const val floodShelter = "Qift Primary School"
    const val floodResourceLabel = "Sample route and shelter · simulated"
    const val coolingPoint = "Qift Youth Center"
    const val heatWindowLabel = "11:00–17:00 · scenario window"

    fun actionFor(role: Role): String = when (role) {
        Role.RESIDENT -> "Review the sample evacuation route and move toward higher ground if instructed by local authorities."
        Role.FARMER -> "Keep people and livestock away from low channels; follow local authority instructions."
        Role.WORKER -> "Pause work near channels and move to a designated safe area."
        Role.OPERATOR -> "Review simulated zone priorities and contact official response teams."
    }

    fun heatActionFor(role: Role): String = when (role) {
        Role.RESIDENT -> "Check on people who may need help and avoid the hottest outdoor periods."
        Role.FARMER -> "Use shade and schedule strenuous field tasks away from peak heat where possible."
        Role.WORKER -> "Use the sample plan as a discussion aid; a qualified supervisor must set actual work/rest rules."
        Role.OPERATOR -> "Review sample cooling resources and follow local public-health guidance."
    }
}
