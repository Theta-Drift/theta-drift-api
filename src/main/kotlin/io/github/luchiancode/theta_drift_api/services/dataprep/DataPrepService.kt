package io.github.luchiancode.theta_drift_api.services.dataprep

import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.services.dataprep.steps.DedupeStep
import io.github.luchiancode.theta_drift_api.services.dataprep.steps.EmbedStep
import io.github.luchiancode.theta_drift_api.services.dataprep.steps.EnhanceStep
import io.github.luchiancode.theta_drift_api.services.dataprep.steps.SeedStep
import org.springframework.stereotype.Service

enum class ProcessStep {
    DEDUPE,
    ENHANCE,
    EMBED,
    ALL,
}

@Service
class DataPrepService(
    private val seedStep: SeedStep,
    private val dedupeStep: DedupeStep,
    private val enhanceStep: EnhanceStep,
    private val embedStep: EmbedStep,
) {
    fun seedInstruments(assetClass: AssetClass, limit: Int): Map<String, String> {
        val seeded = seedStep.execute(assetClass, limit)
        return mapOf("message" to "Seeded $seeded instruments")
    }

    fun processInstruments(step: ProcessStep): Map<String, Map<String, Int>> = buildMap {
        fun runIfSelected(selected: ProcessStep, key: String, execute: () -> Map<String, Int>) {
            if (step == selected || step == ProcessStep.ALL) put(key, execute())
        }

        runIfSelected(ProcessStep.DEDUPE, "dedupe", dedupeStep::execute)
        runIfSelected(ProcessStep.ENHANCE, "enhance", enhanceStep::execute)
        runIfSelected(ProcessStep.EMBED, "embed", embedStep::execute)
    }
}
