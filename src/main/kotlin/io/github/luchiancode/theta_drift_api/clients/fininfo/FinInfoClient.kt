package io.github.luchiancode.theta_drift_api.clients.fininfo

import io.github.luchiancode.theta_drift_api.clients.dtos.InstrumentPageDto
import io.github.luchiancode.theta_drift_api.clients.dtos.QuoteDto
import io.github.luchiancode.theta_drift_api.clients.dtos.RatiosDto
import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import java.net.http.HttpClient
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder
import org.springframework.boot.http.client.HttpClientSettings
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.body

@Component
class FinInfoClient(
    builder: RestClient.Builder,
    settings: HttpClientSettings,
    @param:Value("\${FIN_INFO_BASE_URL:}") baseUrl: String,
) {
    private val restClient: RestClient = builder.baseUrl(baseUrl.trimEnd('/'))
        .requestFactory(

            //TO DO: data sourc eshould support http 2
            ClientHttpRequestFactoryBuilder.jdk()
                .withHttpClientCustomizer { it.version(HttpClient.Version.HTTP_1_1) }
                .build(settings)
        )
        .build()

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

    fun getInstruments(assetClass: AssetClass, offset: Int, limit: Int): InstrumentPageDto? =
        restClient.get()
            .uri {
                it.path("/instruments")
                    .queryParam("assetClass", assetClass.name)
                    .queryParam("offset", offset)
                    .queryParam("limit", limit)
                    .build()
            }
            .retrieve()
            .body<InstrumentPageDto>()
}
