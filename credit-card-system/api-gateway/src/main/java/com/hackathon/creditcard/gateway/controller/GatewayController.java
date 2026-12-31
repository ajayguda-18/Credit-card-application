package com.hackathon.creditcard.gateway.controller;

import com.hackathon.creditcard.gateway.exception.ApiErrorResponse;
import com.hackathon.creditcard.gateway.service.GatewayRouteService;
import com.hackathon.creditcard.gateway.service.GatewayRouteService.RouteTarget;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@Configuration
public class GatewayController {

    private final GatewayRouteService routeService;
    private final RestClient restClient;
    private final String[] allowedOrigins;

    public GatewayController(
        GatewayRouteService routeService,
        @Value("${gateway.allowed-origins:http://localhost:5173,http://localhost:3000}") String allowedOrigins
    ) {
        this.routeService = routeService;
        this.restClient = RestClient.create();
        this.allowedOrigins = Arrays.stream(allowedOrigins.split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .toArray(String[]::new);
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                    .allowedOrigins(allowedOrigins)
                    .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                    .allowedHeaders("*")
                    .allowCredentials(true);
            }
        };
    }

    @GetMapping("/api/gateway/health")
    public ResponseEntity<Map<String, Object>> aggregateHealth() {
        Map<String, String> services = new LinkedHashMap<>();
        routeService.getAllRoutes().values().forEach(target -> {
            try {
                restClient.get()
                    .uri(target.baseUrl() + target.healthPath())
                    .retrieve()
                    .toBodilessEntity();
                services.put(target.serviceName(), "UP");
            } catch (Exception ex) {
                services.put(target.serviceName(), "DOWN");
            }
        });

        boolean allUp = services.values().stream().allMatch("UP"::equals);
        return ResponseEntity.ok(Map.of(
            "gateway", "UP",
            "overallStatus", allUp ? "UP" : "DEGRADED",
            "services", services,
            "timestamp", Instant.now()
        ));
    }

    @RequestMapping({
        "/api/customers", "/api/customers/**",
        "/api/credit-ratings", "/api/credit-ratings/**",
        "/api/decisions", "/api/decisions/**",
        "/api/audits", "/api/audits/**",
        "/api/applications", "/api/applications/**"
    })
    public ResponseEntity<String> proxy(
        HttpServletRequest request,
        @RequestBody(required = false) String body
    ) {
        String path = request.getRequestURI();
        RouteTarget target = routeService.resolve(path)
            .orElseThrow(() -> new IllegalArgumentException("No gateway route configured for path: " + path));

        String query = request.getQueryString();
        String targetUrl = target.baseUrl() + path + (query != null && !query.isBlank() ? "?" + query : "");
        HttpMethod method = HttpMethod.valueOf(request.getMethod());

        try {
            RestClient.RequestBodySpec spec = restClient.method(method).uri(targetUrl);
            String contentType = request.getContentType();
            if (contentType != null && !contentType.isBlank()) {
                spec.contentType(MediaType.parseMediaType(contentType));
            }
            if (body != null && !body.isEmpty() && method != HttpMethod.GET && method != HttpMethod.HEAD) {
                spec.body(body);
            }

            ResponseEntity<String> downstream = spec.retrieve().toEntity(String.class);
            HttpHeaders responseHeaders = new HttpHeaders();
            if (downstream.getHeaders().getContentType() != null) {
                responseHeaders.setContentType(downstream.getHeaders().getContentType());
            } else {
                responseHeaders.setContentType(MediaType.APPLICATION_JSON);
            }
            return new ResponseEntity<>(downstream.getBody(), responseHeaders, downstream.getStatusCode());
        } catch (RestClientResponseException ex) {
            HttpHeaders responseHeaders = new HttpHeaders();
            if (ex.getResponseHeaders() != null && ex.getResponseHeaders().getContentType() != null) {
                responseHeaders.setContentType(ex.getResponseHeaders().getContentType());
            } else {
                responseHeaders.setContentType(MediaType.APPLICATION_JSON);
            }
            return new ResponseEntity<>(ex.getResponseBodyAsString(), responseHeaders, ex.getStatusCode());
        } catch (Exception ex) {
            ApiErrorResponse error = new ApiErrorResponse(
                Instant.now(),
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase(),
                "Downstream service '" + target.serviceName() + "' is unavailable at " + target.baseUrl(),
                path,
                Map.of()
            );
            String json = String.format(
                "{\"timestamp\":\"%s\",\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"path\":\"%s\",\"fieldErrors\":{}}",
                error.timestamp(), error.status(), error.error(),
                error.message().replace("\"", "\\\""), error.path()
            );
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(json);
        }
    }
}
