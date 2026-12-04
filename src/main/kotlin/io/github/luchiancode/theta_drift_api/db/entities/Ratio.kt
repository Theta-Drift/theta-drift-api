package io.github.luchiancode.theta_drift_api.db.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.MapKeyColumn
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity
@Table(name = "ratios")
class Ratio(
    val symbol: String,
    val asOf: LocalDate?,
    val updatedAt: Instant?,
    val fetchedAt: Instant,
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ratio_data", joinColumns = [JoinColumn(name = "ratio_id")])
    @MapKeyColumn(name = "name")
    @Column(name = "value")
    val data: Map<String, BigDecimal> = emptyMap(),
    @get:JsonIgnore
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long? = null,
)
