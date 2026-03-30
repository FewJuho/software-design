package com.example.currencyrateprovider.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Encapsulates all custom gRPC server metrics
 */
@Component
public class GrpcServerMetrics {

    private static final String REQUESTS_METRIC = "grpc.server.requests";
    private static final String ERRORS_METRIC = "grpc.server.errors";
    private static final String DURATION_METRIC = "grpc.server.request.duration";

    private final MeterRegistry registry;

    public GrpcServerMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    /**
     * Records a completed request with its metadata
     *
     * @param method     gRPC method name
     * @param clientId   client identifier
     * @param statusCode gRPC status code
     * @param duration   how long the request took
     */
    public void recordRequest(String method, String clientId, String statusCode, Duration duration) {
        Counter.builder(REQUESTS_METRIC)
            .description("Total gRPC requests received")
            .tag("method", method)
            .tag("client", clientId)
            .tag("status", statusCode)
            .register(registry)
            .increment();

        Timer.builder(DURATION_METRIC)
            .description("gRPC request processing duration")
            .tag("method", method)
            .tag("client", clientId)
            .tag("status", statusCode)
            .publishPercentiles(0.5, 0.75, 0.90, 0.95, 0.99)
            .publishPercentileHistogram()
            .register(registry)
            .record(duration);
    }

    /**
     * Records a server error
     *
     * @param method   gRPC method name
     * @param clientId client identifier
     */
    public void recordError(String method, String clientId) {
        Counter.builder(ERRORS_METRIC)
            .description("Total gRPC server errors (INTERNAL status)")
            .tag("method", method)
            .tag("client", clientId)
            .register(registry)
            .increment();
    }
}