package io.github.luchiancode.theta_drift_api.api.rest

import io.github.luchiancode.theta_drift_api.api.dtos.RatingDto
import io.github.luchiancode.theta_drift_api.services.rating.RatingService
import jakarta.validation.Valid
import jakarta.validation.constraints.NotEmpty
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class RatingController(private val ratingService: RatingService) {

    @PostMapping("/articles/{articleId}/ratings")
    @ResponseStatus(HttpStatus.CREATED)
    fun saveRatings(
        @PathVariable articleId: Long,
        @RequestBody @NotEmpty ratings: List<@Valid RatingDto>,
    ) = ratingService.saveRatings(articleId, ratings)
}
