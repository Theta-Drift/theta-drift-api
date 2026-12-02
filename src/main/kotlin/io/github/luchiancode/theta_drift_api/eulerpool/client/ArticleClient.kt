package io.github.luchiancode.theta_drift_api.eulerpool.client

import io.github.luchiancode.eulerpool.grpc.ArticleServiceGrpc
import io.github.luchiancode.eulerpool.grpc.LatestArticlesRequest
import io.github.luchiancode.eulerpool.grpc.LatestArticlesResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.grpc.client.GrpcChannelFactory
import org.springframework.stereotype.Component

@Configuration
class ArticleClientConfiguration {
    @Bean
    fun articleServiceStub(channels: GrpcChannelFactory): ArticleServiceGrpc.ArticleServiceBlockingStub =
        ArticleServiceGrpc.newBlockingStub(channels.createChannel("article"))
}

@Component
class ArticleClient(private val stub: ArticleServiceGrpc.ArticleServiceBlockingStub) {
    fun getLatestArticles(limit: Int): LatestArticlesResponse =
        stub.getLatestArticles(LatestArticlesRequest.newBuilder().setLimit(limit).build())
}
