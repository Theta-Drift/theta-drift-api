package io.github.luchiancode.theta_drift_api.services.instrument

import io.github.luchiancode.eulerpool_adapter.domain.AssetClass
import io.github.luchiancode.eulerpool_adapter.services.fundamentals.FundamentalsService as EulerpoolFundamentalsService
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import io.github.luchiancode.theta_drift_api.db.mappers.toEntity
import io.github.luchiancode.theta_drift_api.db.repositories.InstrumentRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service
class InstrumentService(
    private val eulerpoolFundamentalsService: EulerpoolFundamentalsService,
    private val instrumentRepository: InstrumentRepository,
) {

    private companion object {
        const val PAGE_SIZE = 250
    }

    fun getInstruments(assetClass: AssetClass, page: Int, size: Int, refresh: Boolean): Page<Instrument>? {
        val pageable = PageRequest.of(page, size)
        if (!refresh) return instrumentRepository.findByAssetClassOrderByIdentifierAsc(assetClass, pageable)

        val fetchedPage = eulerpoolFundamentalsService.getInstruments(assetClass, page, size) ?: return null
        val instruments = fetchedPage.map { it.toEntity() }

        if (instruments.content.isNotEmpty()) {
            instrumentRepository.upsertAll(instruments.content.distinctBy { it.identifier })
        }
        return instruments
    }

    fun seedInstruments(limit: Int): Map<String, String> {
        var seeded = 0
        var page = 0

        while (seeded < limit) {
            val remaining = limit - seeded
            val requestSize = remaining.coerceAtMost(PAGE_SIZE)
            val response = getInstruments(
                assetClass = AssetClass.EQUITY,
                page = page,
                size = requestSize,
                refresh = true,
            ) ?: break

            val count = response.content.size
            if (count == 0) break

            seeded += count.coerceAtMost(remaining)
            if (count < requestSize || seeded >= response.totalElements) break
            page++
        }

        return mapOf("message" to "Seeded $seeded instruments")
    }

}
