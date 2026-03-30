package com.example.currencyrateprovider.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Logs application version and key configuration on startup.
 */
@Component
public class StartupVersionLogger {

    private static final Logger log = LoggerFactory.getLogger(StartupVersionLogger.class);

    private final String applicationName;
    private final String applicationVersion;
    private final int grpcPort;
    private final int httpPort;

    public StartupVersionLogger(
        @Value("${spring.application.name}") String applicationName,
        @Value("${app.version:1.0.0}") String applicationVersion,
        @Value("${grpc.server.port}") int grpcPort,
        @Value("${server.port:8081}") int httpPort) {
        this.applicationName = applicationName;
        this.applicationVersion = applicationVersion;
        this.grpcPort = grpcPort;
        this.httpPort = httpPort;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logVersion() {
        log.info("  Application : {}", applicationName);
        log.info("  Version     : {}", applicationVersion);
        log.info("  gRPC Port   : {}", grpcPort);
        log.info("  HTTP Port   : {} (Actuator/Metrics)", httpPort);
        log.info("  Prometheus  : http://localhost:{}/actuator/prometheus", httpPort);
    }
}