package com.hackathon.creditcard.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackathon.creditcard.application.dto.DownstreamDtos.AuditEventView;
import com.hackathon.creditcard.application.dto.DownstreamDtos.CreditRatingEvalRequest;
import com.hackathon.creditcard.application.dto.DownstreamDtos.CreditRatingEvalResponse;
import com.hackathon.creditcard.application.dto.DownstreamDtos.CustomerUpsertResponse;
import com.hackathon.creditcard.application.dto.DownstreamDtos.DecisionEvalRequest;
import com.hackathon.creditcard.application.dto.DownstreamDtos.DecisionEvalResponse;
import com.hackathon.creditcard.application.dto.SubmitApplicationRequest;
import com.hackathon.creditcard.application.exception.DownstreamServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;

@Component
public class DownstreamServiceClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String customerUrl;
    private final String creditRatingUrl;
    private final String decisionUrl;
    private final String auditUrl;

    public DownstreamServiceClient(
        ObjectMapper objectMapper,
        @Value("${services.customer-url:http://localhost:8081}") String customerUrl,
        @Value("${services.credit-rating-url:http://localhost:8082}") String creditRatingUrl,
        @Value("${services.decision-url:http://localhost:8083}") String decisionUrl,
        @Value("${services.audit-url:http://localhost:8084}") String auditUrl
    ) {
        this.restClient = RestClient.create();
        this.objectMapper = objectMapper;
        this.customerUrl = customerUrl;
        this.creditRatingUrl = creditRatingUrl;
        this.decisionUrl = decisionUrl;
        this.auditUrl = auditUrl;
    }

    public CustomerUpsertResponse upsertCustomer(SubmitApplicationRequest request) {
        try {
            return restClient.put()
                .uri(customerUrl + "/api/customers/upsert")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(CustomerUpsertResponse.class);
        } catch (RestClientResponseException ex) {
            throw new DownstreamServiceException(extractMessage("customer-service", ex), ex.getStatusCode().value());
        } catch (Exception ex) {
            throw new DownstreamServiceException("Unable to reach customer-service: " + ex.getMessage(), 503);
        }
    }

    public CreditRatingEvalResponse evaluateCreditRating(CreditRatingEvalRequest request) {
        try {
            return restClient.post()
                .uri(creditRatingUrl + "/api/credit-ratings/evaluate")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(CreditRatingEvalResponse.class);
        } catch (RestClientResponseException ex) {
            throw new DownstreamServiceException(extractMessage("credit-rating-service", ex), ex.getStatusCode().value());
        } catch (Exception ex) {
            throw new DownstreamServiceException("Unable to reach credit-rating-service: " + ex.getMessage(), 503);
        }
    }

    public DecisionEvalResponse evaluateDecision(DecisionEvalRequest request) {
        try {
            return restClient.post()
                .uri(decisionUrl + "/api/decisions/evaluate")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(DecisionEvalResponse.class);
        } catch (RestClientResponseException ex) {
            throw new DownstreamServiceException(extractMessage("decision-service", ex), ex.getStatusCode().value());
        } catch (Exception ex) {
            throw new DownstreamServiceException("Unable to reach decision-service: " + ex.getMessage(), 503);
        }
    }

    public List<AuditEventView> getAuditEvents(Long applicationId) {
        try {
            List<AuditEventView> events = restClient.get()
                .uri(auditUrl + "/api/audits/applications/" + applicationId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
            return events != null ? events : List.of();
        } catch (Exception ex) {
            return List.of();
        }
    }

    private String extractMessage(String serviceName, RestClientResponseException ex) {
        try {
            JsonNode node = objectMapper.readTree(ex.getResponseBodyAsString());
            if (node.hasNonNull("message")) {
                return node.get("message").asText();
            }
        } catch (Exception ignored) {
            // Fall back to default message
        }
        return serviceName + " returned HTTP " + ex.getStatusCode().value();
    }
}
