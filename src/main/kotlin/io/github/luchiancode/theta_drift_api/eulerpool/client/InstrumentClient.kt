package io.github.luchiancode.theta_drift_api.eulerpool.client

import io.github.luchiancode.eulerpool.grpc.GetInstrumentsRequest
import io.github.luchiancode.eulerpool.grpc.GetInstrumentsResponse
import io.github.luchiancode.eulerpool.grpc.InstrumentServiceGrpc
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.grpc.client.GrpcChannelFactory
import org.springframework.stereotype.Component

@Configuration
class InstrumentClientConfiguration {
    @Bean
    fun instrumentServiceStub(channels: GrpcChannelFactory): InstrumentServiceGrpc.InstrumentServiceBlockingStub =
        InstrumentServiceGrpc.newBlockingStub(channels.createChannel("instrument"))
}

@Component
class InstrumentClient(private val stub: InstrumentServiceGrpc.InstrumentServiceBlockingStub) {
    fun getInstruments(page: Int, size: Int, refresh: Boolean = false): GetInstrumentsResponse =
        stub.getInstruments(
            GetInstrumentsRequest.newBuilder()
                .setPage(page)
                .setSize(size)
                .setRefresh(refresh)
                .build()
        )
}
