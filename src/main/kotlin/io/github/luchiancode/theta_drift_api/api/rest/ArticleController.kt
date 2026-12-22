package io.github.luchiancode.theta_drift_api.api.rest

import io.github.luchiancode.theta_drift_api.api.TICKER_PATTERN
import io.github.luchiancode.theta_drift_api.api.dtos.RatingDto
import io.github.luchiancode.theta_drift_api.api.normalizeTicker
import io.github.luchiancode.theta_drift_api.services.ArticleService
import io.github.luchiancode.theta_drift_api.services.RatingArticleService
import io.github.luchiancode.theta_drift_api.services.RatingService
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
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
    private val articleService: ArticleService,
    private val ratingService: RatingService,
    private val ratingArticleService: RatingArticleService,
) {
    @GetMapping("/articles/search")
    fun searchArticles(
        @RequestParam @NotBlank @Size(max = 500) query: String,
        @RequestParam @Min(1) @Max(30) days: Int,
        @RequestParam(defaultValue = "10") @Min(1) @Max(50) limit: Int,
    ) = articleService.searchArticles(query.trim(), days, limit)

    @GetMapping("/tickers/{ticker}/articles")
    fun tickerArticles(
        @PathVariable @Pattern(regexp = TICKER_PATTERN) ticker: String,
    ) = ratingService.getArticlesForTicker(normalizeTicker(ticker))

    // UI
    @GetMapping("/articles/rated")
    fun getRatedArticles(@RequestParam(defaultValue = "50") @Min(1) @Max(200) limit: Int) =
        ratingArticleService.getRatedArticles(limit)

    // UI
    @GetMapping("/articles/{articleId}/ratings")
    fun getRatedArticle(@PathVariable articleId: Long) = ratingArticleService.getRatedArticle(articleId)

    @PostMapping("/articles/{articleId}/ratings")
    @ResponseStatus(HttpStatus.CREATED)
    fun saveRatings(
        @PathVariable articleId: Long,
        @RequestBody @NotEmpty ratings: List<@Valid RatingDto>,
    ) = ratingArticleService.saveRatings(articleId, ratings)
}
