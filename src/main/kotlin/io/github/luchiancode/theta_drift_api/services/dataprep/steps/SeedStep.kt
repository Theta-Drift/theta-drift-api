package io.github.luchiancode.theta_drift_api.services.dataprep.steps

import io.github.luchiancode.theta_drift_api.clients.fininfo.FinInfoClient
import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.db.mappers.toEntity
import io.github.luchiancode.theta_drift_api.services.instrument.InstrumentService
import org.springframework.stereotype.Component

@Component
class SeedStep(
    private val finInfoClient: FinInfoClient,
    private val instrumentService: InstrumentService,
) {
    private companion object {
        const val PAGE_SIZE = 250
    }

    fun execute(assetClass: AssetClass, limit: Int): Int {
        var seeded = 0
        var offset: Int? = 0

        while (offset != null && seeded < limit) {
            val page = finInfoClient.getInstruments(
                assetClass,
                offset,
                (limit - seeded).coerceAtMost(PAGE_SIZE),
            ) ?: break
            if (page.items.isEmpty()) break

            instrumentService.upsertAll(page.items.distinctBy { it.symbol }.map { it.toEntity(assetClass) })
            seeded += page.items.size
            offset = page.nextOffset
        }

        return seeded
    }
}
