package io.github.luchiancode.theta_drift_api.db.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

enum class ArticleProcessingStatus {
    PROCESSED,
    FAILED,
    NO_OP,
    IN_PROGRESS,
}

@Entity
@Table(name = "article")
class Article(
    @Column(name = "external_id", nullable = false, unique = true)
    val externalId: Long,
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: ArticleProcessingStatus,
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long? = null,
)
