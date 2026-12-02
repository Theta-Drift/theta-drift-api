package io.github.luchiancode.theta_drift_api.service.instrument

import io.github.luchiancode.eulerpool.grpc.AssetClass as GrpcAssetClass
import io.github.luchiancode.eulerpool.grpc.Instrument as GrpcInstrument
import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import io.github.luchiancode.theta_drift_api.db.repositories.InstrumentRepository
import io.github.luchiancode.theta_drift_api.eulerpool.client.InstrumentClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class InstrumentSeedResult(
    val requestedLimit: Int,
    val seeded: Int,
)

@Service
class InstrumentSeedService(
    private val instrumentClient: InstrumentClient,
    private val instrumentRepository: InstrumentRepository,
) {
    private companion object {
        const val PAGE_SIZE = 250
    }

    @Transactional
    fun seed(limit: Int): InstrumentSeedResult {
        val seededInstruments = mutableListOf<Instrument>()
        var page = 0

        while (seededInstruments.size < limit) {
            val remaining = limit - seededInstruments.size
            val requestSize = remaining.coerceAtMost(PAGE_SIZE)
            val response = instrumentClient.getInstruments(
                page = page,
                size = requestSize,
                refresh = false,
            )
            if (response.instrumentsCount == 0) break

            seededInstruments += response.instrumentsList.take(remaining).map { it.toEntity() }
            if (response.instrumentsCount < requestSize || seededInstruments.size >= response.total) break
            page++
        }

        for (instrument in seededInstruments) {
            if (!instrumentRepository.existsByAssetClassAndIdentifier(instrument.assetClass, instrument.identifier)) {
                instrumentRepository.save(instrument)
            }
        }

        return InstrumentSeedResult(requestedLimit = limit, seeded = seededInstruments.size)
    }

    private fun GrpcInstrument.toEntity(): Instrument {
        val entityAssetClass = when (assetClass) {
            GrpcAssetClass.EQUITY -> AssetClass.EQUITY
            GrpcAssetClass.ETF -> AssetClass.ETF
            else -> error("Unsupported asset class: $assetClass")
        }
        return Instrument(
            assetClass = entityAssetClass,
            identifier = identifier,
            isin = isin.nullIfBlank(),
            ticker = ticker.nullIfBlank(),
            name = name.nullIfBlank(),
            sector = sector.nullIfBlank(),
            wkn = wkn.nullIfBlank(),
        )
    }

    private fun String.nullIfBlank(): String? = takeIf(String::isNotBlank)
}
