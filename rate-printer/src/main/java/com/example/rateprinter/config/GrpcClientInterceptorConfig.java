package com.example.rateprinter.config;

import com.example.rateprinter.interceptor.ClientLoggingInterceptor;
import io.grpc.ClientInterceptor;
import net.devh.boot.grpc.client.interceptor.GrpcGlobalClientInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers gRPC client interceptors
 */
@Configuration
public class GrpcClientInterceptorConfig {

    @Bean
    @GrpcGlobalClientInterceptor
    public ClientInterceptor clientLoggingInterceptor(
        @Value("${spring.application.name}") String clientId) {
        return new ClientLoggingInterceptor(clientId);
    }
}