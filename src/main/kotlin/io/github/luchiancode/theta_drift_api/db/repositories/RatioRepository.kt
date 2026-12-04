package io.github.luchiancode.theta_drift_api.db.repositories

import io.github.luchiancode.theta_drift_api.db.entities.Ratio
import org.springframework.data.jpa.repository.JpaRepository

interface RatioRepository : JpaRepository<Ratio, Long> {
    fun findFirstBySymbolOrderByFetchedAtDescIdDesc(symbol: String): Ratio?
}
