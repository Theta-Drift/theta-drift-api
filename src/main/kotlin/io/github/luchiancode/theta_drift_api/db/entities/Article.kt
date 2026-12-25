package io.github.luchiancode.theta_drift_api.db.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.Instant
import org.hibernate.annotations.Array
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes

enum class ArticleProcessingStatus {
    PENDING,
    IN_PROGRESS,
    PROCESSED,
    FAILED,
    NO_OP,
}

@Entity
@Table(name = "articles", uniqueConstraints = [UniqueConstraint(columnNames = ["external_id"])])
class Article(
    @get:JsonIgnore
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    @Column(name = "external_id", nullable = false)
    val externalId: String,
    val title: String,
    val body: String,
    val publisher: String? = null,
    val originalUrl: String? = null,
    val thumbnail: String? = null,
    val publishedAt: Instant,
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: ArticleProcessingStatus = ArticleProcessingStatus.PENDING,
    @get:JsonIgnore
    @JdbcTypeCode(SqlTypes.VECTOR)
    @Array(length = 768)
    @Column(nullable = false)
    val embedding: FloatArray,
    @get:JsonIgnore
    @OneToMany(mappedBy = "article")
    val ratings: List<Rating> = emptyList(),
)
