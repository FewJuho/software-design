package com.example.currencyrateprovider.interceptor;

import com.example.currencyrateprovider.metrics.GrpcServerMetrics;
import io.grpc.ForwardingServerCall;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.Status;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * gRPC Server Interceptor that collects request metrics
 */
@Component
@Order(2)
public class MetricsInterceptor implements ServerInterceptor {
    /**
     * Metadata key for client identification
     * Clients should send this header for per-client metrics breakdown
     */
    static final Metadata.Key<String> CLIENT_ID_KEY =
        Metadata.Key.of("x-client-id", Metadata.ASCII_STRING_MARSHALLER);

    private static final String UNKNOWN_CLIENT = "unknown";

    private final GrpcServerMetrics metrics;

    public MetricsInterceptor(GrpcServerMetrics metrics) {
        this.metrics = metrics;
    }

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
        ServerCall<ReqT, RespT> call,
        Metadata headers,
        ServerCallHandler<ReqT, RespT> next) {

        String methodName = extractMethodName(call);
        String clientId = extractClientId(headers);
        Instant startTime = Instant.now();

        ServerCall<ReqT, RespT> metricsCall = new ForwardingServerCall.SimpleForwardingServerCall<>(call) {

            @Override
            public void close(Status status, Metadata trailers) {
                Duration duration = Duration.between(startTime, Instant.now());
                String statusCode = status.getCode().name();

                metrics.recordRequest(methodName, clientId, statusCode, duration);

                if (status.getCode() == Status.Code.INTERNAL)
                    metrics.recordError(methodName, clientId);

                super.close(status, trailers);
            }
        };

        return next.startCall(metricsCall, headers);
    }

    private <ReqT, RespT> String extractMethodName(ServerCall<ReqT, RespT> call) {
        String fullMethod = call.getMethodDescriptor().getFullMethodName();
        int slashIndex = fullMethod.lastIndexOf('/');
        return slashIndex >= 0 ? fullMethod.substring(slashIndex + 1) : fullMethod;
    }

    private String extractClientId(Metadata headers) {
        String clientId = headers.get(CLIENT_ID_KEY);
        return (clientId != null && !clientId.isBlank()) ? clientId : UNKNOWN_CLIENT;
    }
}