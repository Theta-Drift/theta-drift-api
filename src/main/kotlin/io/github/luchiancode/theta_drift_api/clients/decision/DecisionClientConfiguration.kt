package io.github.luchiancode.theta_drift_api.clients.decision

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.env.Environment
import org.springframework.web.client.RestClient

@Configuration(proxyBeanMethods = false)
class DecisionClientConfiguration {
    @Bean
    fun decisionRestClient(builder: RestClient.Builder, environment: Environment): RestClient {
        val baseUrl = environment.getRequiredProperty("decision.base-url").trimEnd('/')
        val apiKey = environment.getProperty("decision.api-key", "")
        return builder.baseUrl(baseUrl)
            .defaultHeaders { if (apiKey.isNotBlank()) it.setBearerAuth(apiKey) }
            .build()
    }
}
