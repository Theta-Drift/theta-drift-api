package io.github.luchiancode.theta_drift_api.config

import io.github.luchiancode.theta_drift_api.api.ws.ArticleFeedWebSocketHandler
import org.springframework.context.annotation.Configuration
import org.springframework.web.socket.config.annotation.EnableWebSocket
import org.springframework.web.socket.config.annotation.WebSocketConfigurer
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry

@Configuration(proxyBeanMethods = false)
@EnableWebSocket
class WebSocketConfig(
    private val articleFeedWebSocketHandler: ArticleFeedWebSocketHandler,
) : WebSocketConfigurer {
    override fun registerWebSocketHandlers(registry: WebSocketHandlerRegistry) {
        registry.addHandler(articleFeedWebSocketHandler, "/ws/articles")
            .setAllowedOrigins("http://localhost:4200", "http://localhost:4202")
    }
}
