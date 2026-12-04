package io.github.luchiancode.theta_drift_api.db.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import io.github.luchiancode.eulerpool_adapter.domain.AssetClass
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint

@Entity
@Table(name = "instruments", uniqueConstraints = [UniqueConstraint(columnNames = ["asset_class", "identifier"])])
class Instrument(
    @Enumerated(EnumType.STRING) val assetClass: AssetClass,
    val identifier: String,
    val isin: String?,
    val ticker: String? = null,
    val name: String? = null,
    val sector: String? = null,
    val wkn: String? = null,
    @get:JsonIgnore
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long? = null,
)
