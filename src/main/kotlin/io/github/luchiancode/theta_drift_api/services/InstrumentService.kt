package io.github.luchiancode.theta_drift_api.services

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

    fun findAll(): List<Instrument> =
        instrumentRepository.findAll()

    fun findWithoutDescription(): List<Instrument> =
        instrumentRepository.findByDescriptionIsNullOrderByTickerAsc()

    fun findDescribedWithoutEmbedding(excludedDescriptions: List<String>): List<Instrument> =
        instrumentRepository.findByEmbeddingIsNullAndDescriptionIsNotNullOrderByTickerAsc()
            .filter { it.description !in excludedDescriptions }

    fun hasEmbeddings(): Boolean =
        instrumentRepository.existsByEmbeddingIsNotNull()

    fun findClosestTo(embedding: FloatArray): List<Instrument> =
        instrumentRepository.findClosestByEmbedding(embedding, PageRequest.of(0, 150))

    fun insertNew(instruments: List<Instrument>): Int =
        instrumentRepository.insertNew(instruments)

    fun save(instrument: Instrument): Instrument =
        instrumentRepository.save(instrument)
}
