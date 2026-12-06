package com.shoestore.service;

import com.shoestore.dto.ChatMessageDto;
import com.shoestore.dto.ChatRequest;
import com.shoestore.dto.ChatResponse;
import com.shoestore.entity.Product;
import com.shoestore.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private final ProductRepository productRepository;
    private final RestTemplate restTemplate;

    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${ollama.model:llama3.2}")
    private String ollamaModel;

    public ChatService(ProductRepository productRepository) {
        this.productRepository = productRepository;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(60000);
        this.restTemplate = new RestTemplate(factory);
    }

    @Transactional(readOnly = true)
    public ChatResponse chat(ChatRequest request) {
        List<Product> activeProducts = productRepository.findByIsActiveTrue(PageRequest.of(0, 150)).getContent();
        String systemPrompt = buildSystemPrompt(activeProducts);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));

        if (request.getHistory() != null) {
            int start = Math.max(0, request.getHistory().size() - 8);
            for (int i = start; i < request.getHistory().size(); i++) {
                ChatMessageDto msg = request.getHistory().get(i);
                if (msg.getRole() != null && msg.getContent() != null && !msg.getContent().isBlank()) {
                    String role = "assistant".equalsIgnoreCase(msg.getRole()) ? "assistant" : "user";
                    messages.add(Map.of("role", role, "content", msg.getContent()));
                }
            }
        }
        messages.add(Map.of("role", "user", "content", request.getMessage().trim()));

        Map<String, Object> payload = new HashMap<>();
        payload.put("model", ollamaModel);
        payload.put("messages", messages);
        payload.put("stream", false);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

        try {
            String url = ollamaBaseUrl + "/api/chat";
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            Map body = response.getBody();
            if (body != null && body.get("message") instanceof Map<?, ?> messageMap) {
                Object content = messageMap.get("content");
                if (content != null) {
                    return new ChatResponse(content.toString().trim(), ollamaModel, true);
                }
            }
            return new ChatResponse("I received an empty response from the AI model. Please try again.", ollamaModel, true);
        } catch (Exception ex) {
            log.warn("Ollama unavailable at {}: {}", ollamaBaseUrl, ex.getMessage());
            String fallback = buildOfflineFallback(request.getMessage(), activeProducts);
            return new ChatResponse(fallback, ollamaModel, false);
        }
    }

    private String buildSystemPrompt(List<Product> products) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are Stepora AI, a helpful, concise shopping assistant for the Stepora Shoe Store.\n");
        sb.append("Brand quote: \"Style Begins from the Ground Up, and Every Step You Take Reflects Confidence.\"\n");
        sb.append("Available UK sizes for all shoes: UK 6, UK 7, UK 8, UK 9, UK 10, UK 11.\n");
        sb.append("Currency: INR (₹). Checkout uses Razorpay (test mode).\n");
        sb.append("Only recommend shoes from the live Stepora catalog below. Be friendly and keep answers brief.\n\n");
        sb.append("LIVE CATALOG:\n");
        for (Product p : products) {
            String cat = p.getCategory() != null ? p.getCategory().getCategoryName() : "Footwear";
            sb.append(String.format("- %s by %s | Category: %s | Price: ₹%s | Stock: %d\n",
                    p.getName(), p.getBrand(), cat, p.getPrice(), p.getStock()));
        }
        return sb.toString();
    }

    private String buildOfflineFallback(String userMessage, List<Product> products) {
        String q = userMessage.toLowerCase();
        List<Product> matches = new ArrayList<>();
        for (Product p : products) {
            String cat = p.getCategory() != null ? p.getCategory().getCategoryName().toLowerCase() : "";
            if (q.contains(p.getBrand().toLowerCase())
                    || q.contains(p.getName().toLowerCase())
                    || (!cat.isEmpty() && q.contains(cat.split(" ")[0]))) {
                matches.add(p);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Ollama is not running yet on localhost:11434 (model: ").append(ollamaModel).append(").\n");
        sb.append("Install/start Ollama and run `ollama pull ").append(ollamaModel).append("` to enable full AI replies.\n\n");
        if (!matches.isEmpty()) {
            sb.append("Meanwhile, here are matching shoes from Stepora:\n");
            for (int i = 0; i < Math.min(3, matches.size()); i++) {
                Product p = matches.get(i);
                sb.append("• ").append(p.getName()).append(" (").append(p.getBrand()).append(") — ₹").append(p.getPrice()).append("\n");
            }
        } else if (!products.isEmpty()) {
            sb.append("Popular Stepora picks:\n");
            for (int i = 0; i < Math.min(3, products.size()); i++) {
                Product p = products.get(i);
                sb.append("• ").append(p.getName()).append(" — ₹").append(p.getPrice()).append("\n");
            }
        }
        return sb.toString().trim();
    }
}
