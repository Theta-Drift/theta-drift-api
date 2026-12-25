package io.github.luchiancode.theta_drift_api.db.repositories

import io.github.luchiancode.theta_drift_api.db.entities.Article
import io.github.luchiancode.theta_drift_api.db.entities.ArticleProcessingStatus
import jakarta.persistence.LockModeType
import java.time.Instant
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface ArticleRepository : JpaRepository<Article, Long> {
    fun findByStatusOrderByPublishedAtDesc(status: ArticleProcessingStatus, pageable: Pageable): List<Article>

    fun findAllByOrderByPublishedAtDesc(pageable: Pageable): List<Article>

    fun findByExternalIdIn(externalIds: Collection<String>): List<Article>

    fun findDistinctByRatingsInstrumentTickerInOrderByPublishedAtDesc(
        tickers: Collection<String>,
        pageable: Pageable,
    ): List<Article>

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findForUpdateById(id: Long): Article?

    @Query(
        """
        SELECT a
        FROM Article a
        WHERE a.embedding IS NOT NULL
          AND a.publishedAt >= :since
          AND cosine_distance(a.embedding, :queryEmbedding) <= :maxDistance
        ORDER BY cosine_distance(a.embedding, :queryEmbedding), a.publishedAt DESC
        """,
    )
    fun searchByEmbedding(
        @Param("queryEmbedding") queryEmbedding: FloatArray,
        @Param("since") since: Instant,
        @Param("maxDistance") maxDistance: Double,
        pageable: Pageable,
    ): List<Article>
}
