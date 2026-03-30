package com.example.currencyrateprovider.interceptor;

import io.grpc.ForwardingServerCall;
import io.grpc.ForwardingServerCallListener;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * gRPC Server Interceptor that logs incoming requests and outgoing responses
 */
@Component
@Order(1)
public class RequestLoggingInterceptor implements ServerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingInterceptor.class);

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
        ServerCall<ReqT, RespT> call,
        Metadata headers,
        ServerCallHandler<ReqT, RespT> next) {

        String methodName = call.getMethodDescriptor().getFullMethodName();
        String peer = call.getAttributes().toString();

        log.info("gRPC REQUEST  | method={} | peer={}", methodName, peer);

        ServerCall<ReqT, RespT> loggingCall = new ForwardingServerCall.SimpleForwardingServerCall<>(call) {

            @Override
            public void sendMessage(RespT message) {
                log.info("gRPC RESPONSE | method={} | response={}", methodName, message);
                super.sendMessage(message);
            }

            @Override
            public void close(Status status, Metadata trailers) {
                if (!status.isOk()) {
                    log.warn("gRPC ERROR    | method={} | status={} | description={}",
                        methodName, status.getCode(), status.getDescription());
                }
                super.close(status, trailers);
            }
        };

        ServerCall.Listener<ReqT> listener = next.startCall(loggingCall, headers);

        return new ForwardingServerCallListener.SimpleForwardingServerCallListener<>(listener) {

            @Override
            public void onMessage(ReqT message) {
                log.info("gRPC MESSAGE  | method={} | payload={}", methodName, message);
                super.onMessage(message);
            }
        };
    }
}