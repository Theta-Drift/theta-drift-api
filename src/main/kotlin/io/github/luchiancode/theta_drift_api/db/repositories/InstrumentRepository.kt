package io.github.luchiancode.theta_drift_api.db.repositories

import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.transaction.annotation.Transactional

interface InstrumentRepository : JpaRepository<Instrument, Long> {
    fun findByTickerIn(tickers: Collection<String>): List<Instrument>

    fun findByAssetClass(assetClass: AssetClass): List<Instrument>

    fun findByDescriptionIsNullOrderByTickerAsc(): List<Instrument>

    fun findByEmbeddingIsNullAndDescriptionIsNotNullOrderByTickerAsc(): List<Instrument>

    fun existsByEmbeddingIsNotNull(): Boolean

    @Query(
        """
        SELECT i
        FROM Instrument i
        WHERE i.embedding IS NOT NULL
        ORDER BY cosine_distance(i.embedding, :queryEmbedding)
        """,
    )
    fun findClosestByEmbedding(
        @Param("queryEmbedding") queryEmbedding: FloatArray,
        pageable: Pageable,
    ): List<Instrument>

    @Transactional
    fun insertNew(instruments: List<Instrument>): Int {
        val current = findByTickerIn(instruments.map { it.ticker }).map { it.ticker }
        val new = instruments.filter { it.ticker !in current }

        return saveAll(new).size
    }
}
