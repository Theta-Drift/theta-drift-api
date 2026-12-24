package io.github.luchiancode.theta_drift_api.db.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "ratios")
class Ratio(
    @get:JsonIgnore
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val ticker: String,
    val currentPrice: BigDecimal?,
    val marketCap: BigDecimal?,
    val enterpriseValue: BigDecimal?,
    val averageVolume: BigDecimal?,
    val currentRatio: BigDecimal?,
    val quickRatio: BigDecimal?,
    val debtToEquity: BigDecimal?,
    val dividendYield: BigDecimal?,
    val trailingEps: BigDecimal?,
    val enterpriseToEbitda: BigDecimal?,
    val enterpriseToRevenue: BigDecimal?,
    val freeCashflow: BigDecimal?,
    val priceToBook: BigDecimal?,
    @Column(name = "trailing_pe")
    val trailingPE: BigDecimal?,
    @Column(name = "price_to_sales_trailing_12_months")
    val priceToSalesTrailing12Months: BigDecimal?,
    val returnOnAssets: BigDecimal?,
    val returnOnEquity: BigDecimal?,
    val fetchedAt: Instant,
)
