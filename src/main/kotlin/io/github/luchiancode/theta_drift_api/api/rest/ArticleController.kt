package io.github.luchiancode.theta_drift_api.api.rest

import io.github.luchiancode.theta_drift_api.api.TICKER_PATTERN
import io.github.luchiancode.theta_drift_api.api.dtos.RatingDto
import io.github.luchiancode.theta_drift_api.api.normalizeTickers
import io.github.luchiancode.theta_drift_api.services.RatingArticleService
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class ArticleController(
    private val ratingArticleService: RatingArticleService,
) {
    // UI
    @GetMapping("/articles/rated")
    fun getRatedArticles(
        @RequestParam(defaultValue = "") tickers: List<@NotNull @Pattern(regexp = TICKER_PATTERN) String>,
        @RequestParam(defaultValue = "50") @Min(1) @Max(200) limit: Int,
    ) = ratingArticleService.getRatedArticles(normalizeTickers(tickers), limit)

    // UI
    @GetMapping("/articles/{articleId}/ratings")
    fun getRatedArticle(@PathVariable articleId: Long) = ratingArticleService.getRatedArticle(articleId)

    @PostMapping("/articles/{articleId}/ratings")
    @ResponseStatus(HttpStatus.CREATED)
    fun saveRatings(
        @PathVariable articleId: Long,
        @RequestBody ratings: List<@Valid RatingDto>,
        @RequestParam(defaultValue = "false") failed: Boolean,
    ) = ratingArticleService.saveRatings(articleId, ratings, failed)
}
