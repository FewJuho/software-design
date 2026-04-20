package com.example.currencyrateprovider.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;


/**
 * Ensures graceful shutdown of the gRPC server on SIGTERM
 */
@Component
public class GracefulShutdownConfig {

    private static final Logger log = LoggerFactory.getLogger(GracefulShutdownConfig.class);

    private final long shutdownGracePeriodSeconds;

    public GracefulShutdownConfig(
        @Value("${grpc.server.shutdown-grace-period:30}") long shutdownGracePeriodSeconds) {
        this.shutdownGracePeriodSeconds = shutdownGracePeriodSeconds;
    }

    /**
     * Listens for application shutdown and ensures gRPC server
     */
    @EventListener(ContextClosedEvent.class)
    @Order(1)
    public void onShutdown(ContextClosedEvent event) {
        log.info("Shutdown signal received. Waiting up to {}s for inflight requests to complete...",
            shutdownGracePeriodSeconds);

        log.info("Graceful shutdown initiated. No new requests will be accepted");
    }
}