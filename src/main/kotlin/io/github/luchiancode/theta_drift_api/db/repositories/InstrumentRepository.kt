package io.github.luchiancode.theta_drift_api.db.repositories

import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import io.github.luchiancode.theta_drift_api.db.entities.Instrument
import org.springframework.data.jpa.repository.JpaRepository

interface InstrumentRepository : JpaRepository<Instrument, Long> {
    fun existsByAssetClassAndIdentifier(assetClass: AssetClass, identifier: String): Boolean
}
