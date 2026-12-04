package io.github.luchiancode.theta_drift_api.db.entities

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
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
@Table(name = "articles", uniqueConstraints = [UniqueConstraint(columnNames = ["guid", "pub_date"])])
class Article(
    val guid: String,
    val pubDate: Instant,
    val title: String,
    val description: String,
    val link: String? = null,
    val category: String? = null,
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: ArticleProcessingStatus = ArticleProcessingStatus.PENDING,
    @get:JsonIgnore
    @JdbcTypeCode(SqlTypes.VECTOR)
    @Array(length = 768)
    var embedding: FloatArray? = null,
    @get:JsonIgnore
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long? = null,
)
