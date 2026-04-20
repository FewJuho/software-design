package com.example.currencyrateprovider.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Logs application version and key configuration on startup.
 */
@Component
public class StartupVersionLogger {

    private static final Logger log = LoggerFactory.getLogger(StartupVersionLogger.class);

    private final String applicationName;
    private final int grpcPort;
    private final int httpPort;
    private final Optional<BuildProperties> buildProperties;

    public StartupVersionLogger(
        @Value("${spring.application.name}") String applicationName,
        @Value("${grpc.server.port}") int grpcPort,
        @Value("${server.port:8081}") int httpPort,
        Optional<BuildProperties> buildProperties) {
        this.applicationName = applicationName;
        this.grpcPort = grpcPort;
        this.httpPort = httpPort;
        this.buildProperties = buildProperties;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logVersion() {
        String version = buildProperties
            .map(BuildProperties::getVersion)
            .orElse("unknown");
        String buildTime = buildProperties
            .map(bp -> bp.getTime() != null ? bp.getTime().toString() : "unknown")
            .orElse("unknown");

        log.info("Application : {}", applicationName);
        log.info("Version     : {}", version);
        log.info("Build Time  : {}", buildTime);
        log.info("gRPC Port   : {}", grpcPort);
        log.info("HTTP Port   : {} (Actuator)", httpPort);
    }
}