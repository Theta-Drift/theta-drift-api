package io.github.luchiancode.theta_drift_api.services.dataprep.steps

import io.github.luchiancode.theta_drift_api.clients.LLMClient
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import io.github.luchiancode.theta_drift_api.services.InstrumentService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class EnhanceStep(
    private val llmClient: LLMClient,
    private val instrumentService: InstrumentService,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    companion object {
        const val UNKNOWN_DESCRIPTION = "UNKNOWN"
        const val DUPLICATE_DESCRIPTION = "DUPLICATE"
    }

    fun execute(): Map<String, Int> {
        val pending = instrumentService.findWithoutDescription()

        var described = 0
        var unknown = 0
        var failed = 0

        for (instrument in pending) {
            try {
                val description = llmClient.complete(buildDescribePrompt(instrument))
                    .lineSequence()
                    .map { it.trim() }
                    .firstOrNull { it.isNotEmpty() }
                    ?: throw IllegalStateException("Blank description returned for ${instrument.ticker}")

                instrument.description = description
                instrumentService.save(instrument)

                if (description == UNKNOWN_DESCRIPTION) {
                    unknown++
                } else {
                    described++
                }
            } catch (e: Exception) {
                failed++
                logger.warn("Failed generating description for {}: {}", instrument.ticker, e.message)
            }
        }

        return mapOf(
            "described" to described,
            "unknown" to unknown,
            "failed" to failed,
            "remaining" to (pending.size - described - unknown),
        )
    }

    private fun buildDescribePrompt(instrument: Instrument): String {
        val name = instrument.name?.takeIf { it.isNotBlank() } ?: instrument.ticker
        val exchange = instrument.exchange.orEmpty()
        return """
            You write short, factual company descriptions for a financial classifier.

            Instrument:
            - Ticker: ${instrument.ticker}
            - Name: $name
            - Asset class: ${instrument.assetClass.name}
            - Exchange: $exchange

            Write a very short description, 2-3 sentences maximum, explaining what this company or asset is: its main business, main products and main markets.

            Rules:
            - Start with "$name (${instrument.ticker}): ".
            - Facts that stay true for years only. No prices, market caps, recent news, opinions or forecasts.
            - If it's not a company (an index, ETF, commodity or currency), say what it tracks or is.
            - If you don't know this instrument, output exactly: UNKNOWN

            Output only the sentence.
        """.trimIndent()
    }
}
