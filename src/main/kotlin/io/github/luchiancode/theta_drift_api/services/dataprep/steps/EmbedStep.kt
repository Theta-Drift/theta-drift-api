package io.github.luchiancode.theta_drift_api.services.dataprep.steps

import io.github.luchiancode.theta_drift_api.clients.EmbeddingClient
import io.github.luchiancode.theta_drift_api.services.InstrumentService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class EmbedStep(
    private val embeddingClient: EmbeddingClient,
    private val instrumentService: InstrumentService,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun execute(): Map<String, Int> {
        val pending = instrumentService.findDescribedWithoutEmbedding(
            listOf(EnhanceStep.UNKNOWN_DESCRIPTION, EnhanceStep.DUPLICATE_DESCRIPTION),
        )

        var embedded = 0
        var failed = 0

        for (instrument in pending) {
            try {
                instrument.embedding = embeddingClient.embed(instrument.description!!)
                instrumentService.save(instrument)
                embedded++
            } catch (_: Exception) {
                failed++
                logger.warn("Failed embedding description for {}", instrument.ticker)
            }
        }

        return mapOf(
            "embedded" to embedded,
            "failed" to failed,
            "remaining" to (pending.size - embedded),
        )
    }
}
