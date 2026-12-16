package io.github.luchiancode.theta_drift_api.clients.fininfo

import io.github.luchiancode.theta_drift_api.clients.dtos.InstrumentPageDto
import io.github.luchiancode.theta_drift_api.clients.dtos.QuoteDto
import io.github.luchiancode.theta_drift_api.clients.dtos.RatiosDto
import io.github.luchiancode.theta_drift_api.db.entities.AssetClass
import java.net.http.HttpClient
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder
import org.springframework.boot.http.client.HttpClientSettings
import org.springframework.stereotype.Component
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestClient
import org.springframework.web.client.body

@Component
class FinInfoClient(
    builder: RestClient.Builder,
    settings: HttpClientSettings,
    @param:Value("\${FIN_INFO_BASE_URL:http://127.0.0.1:5001}") baseUrl: String,
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    private val restClient: RestClient = builder.baseUrl(baseUrl.trimEnd('/'))
        .requestFactory(

            //TO DO: data sourc eshould support http 2
            ClientHttpRequestFactoryBuilder.jdk()
                .withHttpClientCustomizer { it.version(HttpClient.Version.HTTP_1_1) }
                .build(settings)
        )
        .build()

    fun getQuotes(tickers: List<String>): Map<String, QuoteDto> = try {
        restClient.post()
            .uri("/quotes")
            .body(tickers)
            .retrieve()
            .body<Map<String, QuoteDto>>()
            .orEmpty()
    } catch (e: HttpClientErrorException.NotFound) {
        if (tickers.size == 1) {
            logger.warn("No quote for {}", tickers.single())
            emptyMap()
        } else {
            tickers.flatMap { getQuotes(listOf(it)).entries }.associate { it.toPair() }
        }
    }

    fun getRatios(ticker: String): RatiosDto? = try {
        restClient.get()
            .uri("/ratios/{ticker}", ticker)
            .retrieve()
            .body<RatiosDto>()
    } catch (e: HttpClientErrorException.NotFound) {
        logger.warn("No ratios for {}", ticker)
        null
    }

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
