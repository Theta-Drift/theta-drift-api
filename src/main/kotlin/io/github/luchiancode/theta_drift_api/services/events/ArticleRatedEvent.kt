package io.github.luchiancode.theta_drift_api.services.events

import io.github.luchiancode.theta_drift_api.services.dtos.RatedArticleDto

data class ArticleRatedEvent(val article: RatedArticleDto)
