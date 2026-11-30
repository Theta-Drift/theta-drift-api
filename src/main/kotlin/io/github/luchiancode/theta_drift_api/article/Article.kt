package io.github.luchiancode.theta_drift_api.article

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
    @Column(nullable = false, unique = true)
    val guid: String,
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: ArticleProcessingStatus,
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long? = null,
)
