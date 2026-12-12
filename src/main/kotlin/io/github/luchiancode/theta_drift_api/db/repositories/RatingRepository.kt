package io.github.luchiancode.theta_drift_api.db.repositories

import io.github.luchiancode.theta_drift_api.db.entities.Rating
import org.springframework.data.jpa.repository.JpaRepository

interface RatingRepository : JpaRepository<Rating, Long> {
    fun findByArticleId(articleId: Long): List<Rating>
}
