package com.nisargas.webhook;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookService {

    private final RestTemplate restTemplate;
    private final SqlSolverService sqlSolverService;
    private final ObjectMapper objectMapper;
    private final String generateUrl;
    private final String name;
    private final String regNo;
    private final String email;

    public WebhookService(RestTemplate restTemplate, SqlSolverService sqlSolverService) {
        this.restTemplate = restTemplate;
        this.sqlSolverService = sqlSolverService;
        this.objectMapper = new ObjectMapper();
        this.generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        this.name = "John Doe";
        this.regNo = "REG12347";
        this.email = "john@example.com";
    }

    public void executeFlow() {
        try {
            Map<String, String> req = new HashMap<>();
            req.put("name", name);
            req.put("regNo", regNo);
            req.put("email", email);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(req, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(generateUrl, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode node = objectMapper.readTree(response.getBody());
                String webhook = node.has("webhook") ? node.get("webhook").asText() : null;
                String accessToken = node.has("accessToken") ? node.get("accessToken").asText() : null;

                if (webhook != null && accessToken != null) {
                    String finalQuery = sqlSolverService.solveForRegNo(regNo);
                    submitFinalQuery(webhook, accessToken, finalQuery);
                } else {
                    System.err.println("Webhook or accessToken not present in response");
                }
            } else {
                System.err.println("Failed to generate webhook: " + response.getStatusCode());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void submitFinalQuery(String webhookUrl, String accessToken, String finalQuery) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);
            Map<String, String> body = new HashMap<>();
            body.put("finalQuery", finalQuery);
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> resp = restTemplate.postForEntity(webhookUrl, entity, String.class);
            System.out.println("Submission response status: " + resp.getStatusCode());
            if (resp.getBody() != null) {
                System.out.println("Submission response body: " + resp.getBody());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
