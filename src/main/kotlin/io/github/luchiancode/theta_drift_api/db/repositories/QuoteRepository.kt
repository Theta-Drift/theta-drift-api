package io.github.luchiancode.theta_drift_api.db.repositories

import io.github.luchiancode.theta_drift_api.db.entities.Quote
import org.springframework.data.jpa.repository.JpaRepository

interface QuoteRepository : JpaRepository<Quote, Long> {
    fun findFirstBySymbolOrderByFetchedAtDescIdDesc(symbol: String): Quote?
}
