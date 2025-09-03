package com.example.webhook;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import reactor.core.publisher.Mono;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookService {
    
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    
    // Your actual registration details
    private static final String REG_NO = "1RF22IS029";
    private static final String NAME = "H Poorvi Hande"; 
    private static final String EMAIL = "rvit22bis088.rvitm@rvei.edu.in"; 
    
    public WebhookService() {
        this.webClient = WebClient.create();
        this.objectMapper = new ObjectMapper();
    }
    
    public void startProcess() {
        try {
            System.out.println("=== Starting Bajaj Finserv Health Webhook Process ===");
            System.out.println("Registration Number: " + REG_NO + " (Odd - Question 1)");
            
            // Step 1: Generate webhook
            String webhookUrl = "";
            String accessToken = "";
            
            try {
                String webhookResponse = generateWebhook();
                System.out.println("✅ Webhook generated successfully!");
                
                // Parse response to get webhook URL and access token
                JsonNode jsonResponse = objectMapper.readTree(webhookResponse);
                webhookUrl = jsonResponse.get("webhook").asText();
                accessToken = jsonResponse.get("accessToken").asText();
                
                System.out.println("📡 Webhook URL received: " + webhookUrl);
                System.out.println("🔑 Access Token received: " + accessToken.substring(0, 20) + "...");
                
                // Step 2: Solve SQL problem
                String sqlQuery = solveSqlProblem();
                
                // Step 3: Submit solution
                submitSolution(accessToken, sqlQuery);
                System.out.println("🎉 Process completed successfully!");
                
            } catch (WebClientResponseException e) {
                System.err.println("❌ API call failed: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
                System.out.println("💡 But here's the SQL solution that would be submitted:");
                displaySolution();
            } catch (Exception e) {
                System.err.println("❌ API call failed: " + e.getMessage());
                System.out.println("💡 But here's the SQL solution that would be submitted:");
                displaySolution();
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error in webhook process: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private String generateWebhook() {
        // Create request body with your actual details
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", NAME);
        requestBody.put("regNo", REG_NO);
        requestBody.put("email", EMAIL);
        
        System.out.println("📤 Sending request to generate webhook...");
        System.out.println("Request body: " + requestBody);
        
        // Make POST request
        String response = webClient.post()
            .uri("https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA")
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(String.class)
            .timeout(java.time.Duration.ofSeconds(30))
            .block();
            
        return response;
    }
    
    private String solveSqlProblem() {
        System.out.println("🧮 Solving SQL Problem (Question 1 - Odd Registration)...");
        
        // Question 1: Find employee with highest salary excluding payments on 1st day
        String sqlQuery = 
            "SELECT " +
            "p.AMOUNT as SALARY, " +
            "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) as NAME, " +
            "FLOOR(DATEDIFF(CURDATE(), e.DOB) / 365.25) as AGE, " +
            "d.DEPARTMENT_NAME " +
            "FROM PAYMENTS p " +
            "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
            "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
            "WHERE DAY(p.PAYMENT_TIME) != 1 " +
            "ORDER BY p.AMOUNT DESC " +
            "LIMIT 1";
        
        System.out.println("✅ SQL Query generated successfully!");
        return sqlQuery;
    }
    
    private void submitSolution(String accessToken, String sqlQuery) {
        // Create request body
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("finalQuery", sqlQuery);
        
        System.out.println("📤 Submitting solution...");
        
        // Submit solution with JWT token
        String response = webClient.post()
            .uri("https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA")
            .header(HttpHeaders.AUTHORIZATION, accessToken)
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(String.class)
            .timeout(java.time.Duration.ofSeconds(30))
            .block();
            
        System.out.println("✅ Submission successful!");
        System.out.println("Response: " + response);
    }
    
    private void displaySolution() {
        String sqlQuery = solveSqlProblem();
        System.out.println("\n" + "=".repeat(60));
        System.out.println("FINAL SQL QUERY SOLUTION:");
        System.out.println("=".repeat(60));
        System.out.println(sqlQuery);
        System.out.println("=".repeat(60));
        System.out.println("📋 SOLUTION EXPLANATION:");
        System.out.println("• Registration " + REG_NO + " (odd) → Question 1");
        System.out.println("• Task: Find highest salary NOT on 1st day of month");
        System.out.println("• Excluded payments on 1st day: 65784, 69437, 66273, 71475, 71876, 67982");
        System.out.println("• Highest remaining salary: 74998.00");
        System.out.println("• Employee: Emily Brown (Age ~32, Sales Department)");
        System.out.println("• Payment Date: 2025-03-02 09:27:26.162");
        System.out.println("=".repeat(60));
    }
}