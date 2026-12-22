package io.github.luchiancode.theta_drift_api.services.instrument

import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import io.github.luchiancode.theta_drift_api.db.repositories.InstrumentRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service
class InstrumentService(
    private val instrumentRepository: InstrumentRepository,
) {

    fun findByTickerIn(tickers: Collection<String>): List<Instrument> =
        instrumentRepository.findByTickerIn(tickers)

    fun findByAssetClass(assetClass: AssetClass): List<Instrument> =
        instrumentRepository.findByAssetClass(assetClass)

    fun findWithoutDescription(): List<Instrument> =
        instrumentRepository.findByDescriptionIsNullOrderByTickerAsc()

    fun findDescribedWithoutEmbedding(excludedDescription: String): List<Instrument> =
        instrumentRepository.findByEmbeddingIsNullAndDescriptionIsNotNullOrderByTickerAsc()
            .filter { it.description != excludedDescription }

    fun hasEmbeddings(): Boolean =
        instrumentRepository.existsByEmbeddingIsNotNull()

    fun findClosestTo(embedding: FloatArray): List<Instrument> =
        instrumentRepository.findClosestByEmbedding(embedding, PageRequest.of(0, 150))

    fun upsertAll(instruments: List<Instrument>) =
        instrumentRepository.upsertAll(instruments)

    fun save(instrument: Instrument): Instrument =
        instrumentRepository.save(instrument)

    fun deleteAllInBatch(instruments: List<Instrument>) =
        instrumentRepository.deleteAllInBatch(instruments)
}
