package io.github.luchiancode.theta_drift_api.services.dataprep

import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.services.dataprep.steps.DedupeStep
import io.github.luchiancode.theta_drift_api.services.dataprep.steps.EmbedStep
import io.github.luchiancode.theta_drift_api.services.dataprep.steps.EnhanceStep
import io.github.luchiancode.theta_drift_api.services.dataprep.steps.SeedStep
import org.springframework.stereotype.Service

enum class ProcessStep {
    DEDUPE, ENHANCE, EMBED, ALL,
}

@Service
class DataPrepService(
    private val seedStep: SeedStep,
    private val dedupeStep: DedupeStep,
    private val enhanceStep: EnhanceStep,
    private val embedStep: EmbedStep,
) {
    fun seedInstruments(assetClass: AssetClass, limit: Int, country: String): Map<String, String> {
        val seeded = seedStep.execute(assetClass, limit, country)
        return mapOf("message" to "Seeded $seeded instruments")
    }

    fun processInstruments(step: ProcessStep): Map<String, Map<String, Int>> = when (step) {
        ProcessStep.DEDUPE -> mapOf("dedupe" to dedupeStep.execute())
        ProcessStep.ENHANCE -> mapOf("enhance" to enhanceStep.execute())
        ProcessStep.EMBED -> mapOf("embed" to embedStep.execute())

        ProcessStep.ALL -> mapOf(
            "dedupe" to dedupeStep.execute(),
            "enhance" to enhanceStep.execute(),
            "embed" to embedStep.execute(),
        )
    }
}
