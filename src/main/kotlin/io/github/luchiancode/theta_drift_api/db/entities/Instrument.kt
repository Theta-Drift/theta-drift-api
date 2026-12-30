package io.github.luchiancode.theta_drift_api.db.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import org.hibernate.annotations.Array
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes

enum class AssetClass {
    EQUITY,
    ETF,
    MUTUALFUND,
    COMMODITY,
}

@Entity
@Table(name = "instruments", uniqueConstraints = [UniqueConstraint(columnNames = ["ticker"])])
class Instrument(
    @get:JsonIgnore
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val ticker: String,
    @Enumerated(EnumType.STRING) val assetClass: AssetClass,
    val name: String? = null,
    @JdbcTypeCode(SqlTypes.ARRAY) val aliases: List<String> = emptyList(),
    val exchange: String? = null,
    val currency: String? = null,
    val reportCurrency: String? = null,
    var description: String? = null,
    @get:JsonIgnore
    @JdbcTypeCode(SqlTypes.VECTOR)
    @Array(length = 768)
    var embedding: FloatArray? = null,
    @get:JsonIgnore
    @OneToMany(mappedBy = "instrument")
    val ratings: List<Rating> = emptyList(),
)
