package com.example.rateprinter.interceptor;

import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.ForwardingClientCall;
import io.grpc.ForwardingClientCallListener;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * gRPC Client Interceptor that logs outgoing requests and incoming responses
 */
public class ClientLoggingInterceptor implements ClientInterceptor {

    private static final Logger log = LoggerFactory.getLogger(ClientLoggingInterceptor.class);

    static final Metadata.Key<String> CLIENT_ID_KEY =
        Metadata.Key.of("x-client-id", Metadata.ASCII_STRING_MARSHALLER);

    private final String clientId;

    public ClientLoggingInterceptor(String clientId) {
        this.clientId = clientId;
    }

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
        MethodDescriptor<ReqT, RespT> method,
        CallOptions callOptions,
        Channel next) {

        String methodName = method.getFullMethodName();

        return new ForwardingClientCall.SimpleForwardingClientCall<>(
            next.newCall(method, callOptions)) {

            @Override
            public void start(Listener<RespT> responseListener, Metadata headers) {
                headers.put(CLIENT_ID_KEY, clientId);

                log.info("CLIENT REQUEST  | method={} | clientId={}", methodName, clientId);

                Listener<RespT> loggingListener = new ForwardingClientCallListener
                    .SimpleForwardingClientCallListener<>(responseListener) {

                    @Override
                    public void onMessage(RespT message) {
                        log.info("CLIENT RESPONSE | method={} | response={}", methodName, message);
                        super.onMessage(message);
                    }

                    @Override
                    public void onClose(Status status, Metadata trailers) {
                        if (status.isOk())
                            log.info("CLIENT COMPLETE | method={} | status=OK", methodName);
                        else {
                            log.warn("CLIENT ERROR    | method={} | status={} | description={}",
                                methodName, status.getCode(), status.getDescription());
                        }
                        super.onClose(status, trailers);
                    }
                };

                super.start(loggingListener, headers);
            }

            @Override
            public void sendMessage(ReqT message) {
                log.info("CLIENT MESSAGE  | method={} | payload={}", methodName, message);
                super.sendMessage(message);
            }
        };
    }
}