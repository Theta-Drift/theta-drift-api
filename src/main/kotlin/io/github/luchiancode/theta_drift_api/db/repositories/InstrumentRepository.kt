package io.github.luchiancode.theta_drift_api.db.repositories

import io.github.luchiancode.eulerpool_adapter.domain.AssetClass
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.transaction.annotation.Transactional

interface InstrumentRepository : JpaRepository<Instrument, Long> {
    fun findByAssetClassOrderByIdentifierAsc(assetClass: AssetClass, pageable: Pageable): Page<Instrument>

    fun findByAssetClassAndIdentifier(assetClass: AssetClass, identifier: String): Instrument?

    fun findByTickerIn(tickers: Collection<String>): List<Instrument>

    @Transactional
    fun upsertAll(instruments: List<Instrument>) {
        for (instrument in instruments) {
            val existing = findByAssetClassAndIdentifier(
                instrument.assetClass,
                instrument.identifier,
            )
            save(
                Instrument(
                    id = existing?.id,
                    assetClass = instrument.assetClass,
                    identifier = instrument.identifier,
                    isin = instrument.isin,
                    ticker = instrument.ticker,
                    name = instrument.name,
                    sector = instrument.sector,
                    wkn = instrument.wkn,
                ),
            )
        }
    }
}
