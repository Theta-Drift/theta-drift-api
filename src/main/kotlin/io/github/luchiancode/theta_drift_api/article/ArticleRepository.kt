package io.github.luchiancode.theta_drift_api.article

import org.springframework.data.jpa.repository.JpaRepository

interface ArticleRepository : JpaRepository<Article, Long> {
    fun existsByGuid(guid: String): Boolean
}
