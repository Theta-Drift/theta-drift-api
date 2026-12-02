package io.github.luchiancode.theta_drift_api.db.repositories

import io.github.luchiancode.theta_drift_api.db.entities.Article
import org.springframework.data.jpa.repository.JpaRepository

interface ArticleRepository : JpaRepository<Article, Long> {
    fun existsByExternalId(externalId: Long): Boolean
}
