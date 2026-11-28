package com.klef.soa.sdp.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("user-service", route -> route.path("/user/**").uri("lb://USERSERVICE"))
                .route("complaint-service", route -> route.path("/complaint/**").uri("lb://COMPLAINTSERVICE"))
                .route("assignment-service", route -> route.path("/assignment/**").uri("lb://ASSIGNMENTSERVICE"))
                .route("notification-service", route -> route.path("/notification/**").uri("lb://NOTIFICATIONSERVICE"))
                .build();
    }
}
