package com.example.webhookapp;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Service
public class service {

    WebClient webClient;
    public service(WebClient.Builder builder) {
        webClient = builder.build();
    }

    public void startProcess() {

        String name = "Riya Gandhi";
        String regNo = "ADT23SOCB1548";
        String email = "riyagandhi5551@gmail.com";
        GenerateRequest req = new GenerateRequest(name, regNo, email);

        GenerateResponse res = webClient.post()
                .uri("https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA")
                .bodyValue(req)
                .retrieve()
                .bodyToMono(GenerateResponse.class)
                .block();

        System.out.println("Webhook: " + res.getWebhook());
        System.out.println("Token: " + res.getAccessToken());
        String query = getQuery(regNo);
        sendData(res.getWebhook(), res.getAccessToken(), query);
    }

    private String getQuery(String regNo) {
        int num = Integer.parseInt(regNo.substring(regNo.length() - 2));
        if (num % 2 == 0) {
            return "SELECT department, COUNT(*) AS total_employees FROM employees GROUP BY department ORDER BY total_employees DESC;";

        } else {
            return "SELECT * FROM employees;";
        }
    }

    private void sendData(String url, String token, String query) {

        Map<String, String> map = new HashMap<>();
        map.put("finalQuery", query);

        webClient.post()
                .uri(url)
                .header("Authorization", token)
                .header("Content-Type", "application/json")
                .bodyValue(map)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        System.out.println("Submitted successfully");
    }
}