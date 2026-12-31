package com.hackathon.creditcard.gateway.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class GatewayRouteService {

    private final Map<String, RouteTarget> prefixRoutes = new LinkedHashMap<>();

    public record RouteTarget(String serviceName, String baseUrl, String healthPath) {
    }

    public GatewayRouteService(
        @Value("${gateway.routes.customers:http://localhost:8081}") String customersUrl,
        @Value("${gateway.routes.credit-ratings:http://localhost:8082}") String ratingsUrl,
        @Value("${gateway.routes.decisions:http://localhost:8083}") String decisionsUrl,
        @Value("${gateway.routes.audits:http://localhost:8084}") String auditsUrl,
        @Value("${gateway.routes.applications:http://localhost:8085}") String applicationsUrl
    ) {
        prefixRoutes.put("/api/customers", new RouteTarget("customer-service", customersUrl, "/api/customers/health"));
        prefixRoutes.put("/api/credit-ratings", new RouteTarget("credit-rating-service", ratingsUrl, "/api/credit-ratings/health"));
        prefixRoutes.put("/api/decisions", new RouteTarget("decision-service", decisionsUrl, "/api/decisions/health"));
        prefixRoutes.put("/api/audits", new RouteTarget("audit-service", auditsUrl, "/api/audits/health"));
        prefixRoutes.put("/api/applications", new RouteTarget("application-service", applicationsUrl, "/api/applications/health"));
    }

    public Optional<RouteTarget> resolve(String requestPath) {
        return prefixRoutes.entrySet().stream()
            .filter(entry -> requestPath.equals(entry.getKey()) || requestPath.startsWith(entry.getKey() + "/"))
            .map(Map.Entry::getValue)
            .findFirst();
    }

    public Map<String, RouteTarget> getAllRoutes() {
        return prefixRoutes;
    }
}
