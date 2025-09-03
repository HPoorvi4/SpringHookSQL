package com.example.webhook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class WebhookApplication {
    
    public static void main(String[] args) {
        // Start the Spring Boot application
        ConfigurableApplicationContext context = SpringApplication.run(WebhookApplication.class, args);
        
        // Get the WebhookService bean and start the process
        WebhookService webhookService = context.getBean(WebhookService.class);
        webhookService.startProcess();
        
        // Optionally close the context after processing
        // context.close();
    }
}