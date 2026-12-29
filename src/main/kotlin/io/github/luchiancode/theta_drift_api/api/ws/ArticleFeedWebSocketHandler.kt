package io.github.luchiancode.theta_drift_api.api.ws

import io.github.luchiancode.theta_drift_api.services.events.ArticleRatedEvent
import java.util.concurrent.ConcurrentHashMap
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionalEventListener
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.handler.TextWebSocketHandler
import tools.jackson.databind.json.JsonMapper

@Component
class ArticleFeedWebSocketHandler(
    private val jsonMapper: JsonMapper,
) : TextWebSocketHandler() {

    private val sessions = ConcurrentHashMap.newKeySet<WebSocketSession>()

    override fun afterConnectionEstablished(session: WebSocketSession) {
        sessions.add(session)
    }

    override fun afterConnectionClosed(session: WebSocketSession, status: CloseStatus) {
        sessions.remove(session)
    }

    override fun handleTransportError(session: WebSocketSession, exception: Throwable) {
        sessions.remove(session)
    }

    @TransactionalEventListener(ArticleRatedEvent::class)
    fun onArticleRated(event: ArticleRatedEvent) {
        val message = TextMessage(jsonMapper.writeValueAsString(event.article))

        sessions.forEach { send(it, message) }
    }

    private fun send(session: WebSocketSession, message: TextMessage) {
        try {
            synchronized(session) {
                if (session.isOpen) session.sendMessage(message)
            }
        } catch (_: Exception) {
            sessions.remove(session)
        }
    }
}
