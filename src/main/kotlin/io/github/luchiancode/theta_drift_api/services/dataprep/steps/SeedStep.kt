package io.github.luchiancode.theta_drift_api.services.dataprep.steps

import io.github.luchiancode.theta_drift_api.clients.FinInfoClient
import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.db.mappers.toEntity
import io.github.luchiancode.theta_drift_api.services.InstrumentService
import org.springframework.stereotype.Component

@Component
class SeedStep(
    private val finInfoClient: FinInfoClient,
    private val instrumentService: InstrumentService,
) {
    private companion object {
        const val PAGE_SIZE = 250
    }

    fun execute(assetClass: AssetClass, limit: Int, country: String): Int {
        var checked = 0
        var added = 0
        var offset: Int? = 0

        while (offset != null && checked < limit) {
            val page = finInfoClient.getInstruments(
                assetClass,
                country,
                offset,
                (limit - checked).coerceAtMost(PAGE_SIZE),
            ) ?: break
            if (page.items.isEmpty()) break

            added += instrumentService.insertNew(page.items.distinctBy { it.symbol }.map { it.toEntity(assetClass) })
            checked += page.items.size
            offset = page.nextOffset
        }

        return added
    }
}
