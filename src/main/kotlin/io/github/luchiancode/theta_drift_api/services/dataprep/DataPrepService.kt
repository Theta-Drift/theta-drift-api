package io.github.luchiancode.theta_drift_api.services.dataprep

import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.jobs.InstrumentsAlteredEvent
import io.github.luchiancode.theta_drift_api.services.dataprep.steps.DedupeStep
import io.github.luchiancode.theta_drift_api.services.dataprep.steps.EnhanceStep
import io.github.luchiancode.theta_drift_api.services.dataprep.steps.SeedStep
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service

@Service
class DataPrepService(
    private val seedStep: SeedStep,
    private val dedupeStep: DedupeStep,
    private val enhanceStep: EnhanceStep,
    private val eventPublisher: ApplicationEventPublisher,
) {
    fun seedInstruments(assetClass: AssetClass, limit: Int): Map<String, String> {
        val seeded = seedStep.execute(assetClass, limit)
        if (seeded > 0) {
            eventPublisher.publishEvent(InstrumentsAlteredEvent)
        }
        return mapOf("message" to "Seeded $seeded instruments")
    }

    fun processInstruments(): Map<String, Map<String, Int>> {
        val dedupe = dedupeStep.execute()
        val enhance = enhanceStep.execute()

        if ((dedupe["removed"] ?: 0) > 0 || (enhance["described"] ?: 0) > 0 || (enhance["unknown"] ?: 0) > 0) {
            eventPublisher.publishEvent(InstrumentsAlteredEvent)
        }

        return mapOf("dedupe" to dedupe, "enhance" to enhance)
    }
}
