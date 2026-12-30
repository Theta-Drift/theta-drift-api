package io.github.luchiancode.theta_drift_api.clients

import io.github.luchiancode.theta_drift_api.clients.dtos.InstrumentPageDto
import io.github.luchiancode.theta_drift_api.clients.dtos.OhlcvDto
import io.github.luchiancode.theta_drift_api.clients.dtos.QuoteDto
import io.github.luchiancode.theta_drift_api.clients.dtos.RatiosDto
import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.body

@Component
class FinInfoClient(
    builder: RestClient.Builder,
    @param:Value("\${FIN_INFO_BASE_URL:}") baseUrl: String,
) {
    private val restClient: RestClient = builder.baseUrl(baseUrl).build()

    fun getQuotes(tickers: List<String>): Map<String, QuoteDto> =
        restClient.post()
            .uri("/quotes")
            .body(tickers)
            .retrieve()
            .body<Map<String, QuoteDto>>()
            .orEmpty()

    fun getRatios(ticker: String): RatiosDto? =
        restClient.get()
            .uri("/ratios/{ticker}", ticker)
            .retrieve()
            .body<RatiosDto>()

    fun getOhlcv(ticker: String, period: String, interval: String): List<OhlcvDto> =
        restClient.get()
            .uri {
                it.path("/ohlcv/{ticker}")
                    .queryParam("period", period)
                    .queryParam("interval", interval)
                    .build(ticker)
            }
            .retrieve()
            .body<List<OhlcvDto>>()
            .orEmpty()

    fun getInstruments(assetClass: AssetClass, country: String, offset: Int, limit: Int): InstrumentPageDto? =
        restClient.get()
            .uri {
                it.path("/instruments")
                    .queryParam("assetClass", assetClass.name)
                    .queryParam("country", country)
                    .queryParam("offset", offset)
                    .queryParam("limit", limit)
                    .build()
            }
            .retrieve()
            .body<InstrumentPageDto>()
}
