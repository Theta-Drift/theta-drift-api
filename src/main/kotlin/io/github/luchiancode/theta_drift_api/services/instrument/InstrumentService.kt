package io.github.luchiancode.theta_drift_api.services.instrument

import io.github.luchiancode.theta_drift_api.clients.fininfo.FinInfoClient
import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.db.mappers.toEntity
import io.github.luchiancode.theta_drift_api.db.repositories.InstrumentRepository
import io.github.luchiancode.theta_drift_api.jobs.InstrumentsSeededEvent
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service

@Service
class InstrumentService(
    private val finInfoClient: FinInfoClient,
    private val instrumentRepository: InstrumentRepository,
    private val eventPublisher: ApplicationEventPublisher,
) {

    private companion object {
        const val PAGE_SIZE = 250
    }

    fun seedInstruments(limit: Int, assetClass: AssetClass): Map<String, String> {
        var seeded = 0
        var offset: Int? = 0

        while (offset != null && seeded < limit) {
            val page = finInfoClient.getInstruments(assetClass, offset, (limit - seeded).coerceAtMost(PAGE_SIZE))
                ?: break
            if (page.items.isEmpty()) break

            instrumentRepository.upsertAll(page.items.distinctBy { it.symbol }.map { it.toEntity(assetClass) })
            seeded += page.items.size
            offset = page.nextOffset
        }

        eventPublisher.publishEvent(InstrumentsSeededEvent)

        return mapOf("message" to "Seeded $seeded instruments")
    }
}
