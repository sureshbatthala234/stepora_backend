package com.shoestore.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shoestore.dto.ChatMessageDto;
import com.shoestore.dto.ChatRequest;
import com.shoestore.dto.ChatResponse;
import com.shoestore.entity.Product;
import com.shoestore.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private static final String GEMINI_ENDPOINT_TEMPLATE =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";
    private static final Pattern MAX_PRICE_PATTERN = Pattern.compile(
            "(?:under|below|less\\s+than|within|up\\s*to|upto|max(?:imum)?|<=?)\\s*(?:rs\\.?|inr|₹)?\\s*(\\d+(?:,\\d{3})*(?:\\.\\d+)?)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern MIN_PRICE_PATTERN = Pattern.compile(
            "(?:above|over|more\\s+than|at\\s*least|min(?:imum)?|>=?)\\s*(?:rs\\.?|inr|₹)?\\s*(\\d+(?:,\\d{3})*(?:\\.\\d+)?)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Set<String> STOP_WORDS = Set.of(
            "the", "and", "for", "with", "show", "give", "find", "any", "are", "you", "have",
            "can", "need", "want", "looking", "best", "good", "please", "shoes", "shoe",
            "footwear", "pair", "pairs", "what", "which", "available", "under", "below",
            "above", "over", "less", "than", "more", "price", "prices", "rate", "cost",
            "inr", "rs", "stepora", "in", "on", "to", "of", "me", "my", "is"
    );

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${ai.gemini.api-key:}")
    private String geminiApiKey = "";

    @Value("${ai.gemini.model:gemini-2.5-flash}")
    private String geminiModel = "gemini-2.5-flash";

    @Value("${ai.openai.base-url:https://api.groq.com/openai/v1/chat/completions}")
    private String openAiBaseUrl = "https://api.groq.com/openai/v1/chat/completions";

    @Value("${ai.openai.api-key:}")
    private String openAiApiKey = "";

    @Value("${ai.openai.model:llama-3.3-70b-versatile}")
    private String openAiModel = "llama-3.3-70b-versatile";

    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl = "http://localhost:11434";

    @Value("${ollama.model:llama3.2}")
    private String ollamaModel = "llama3.2";

    public ChatService(ProductRepository productRepository, ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Transactional(readOnly = true)
    public ChatResponse chat(ChatRequest request) {
        String userMessage = request.getMessage() != null ? request.getMessage().trim() : "";
        List<Product> activeProducts = productRepository.findByIsActiveTrue(PageRequest.of(0, 200)).getContent();
        String systemPrompt = buildSystemPrompt(activeProducts);
        List<ChatMessageDto> history = extractRecentHistory(request.getHistory());

        // Prefer cloud LLMs in hosted deployments, then Ollama (local/tunnel), then smart catalog assistant
        String geminiReply = callGeminiIfConfigured(systemPrompt, history, userMessage);
        if (geminiReply != null) {
            return new ChatResponse(geminiReply, geminiModel, true);
        }

        String openAiReply = callOpenAiCompatibleIfConfigured(systemPrompt, history, userMessage);
        if (openAiReply != null) {
            return new ChatResponse(openAiReply, openAiModel, true);
        }

        String ollamaReply = callOllamaIfConfigured(systemPrompt, history, userMessage);
        if (ollamaReply != null) {
            return new ChatResponse(ollamaReply, ollamaModel, true);
        }

        String fallback = buildSmartCatalogFallback(userMessage, activeProducts);
        return new ChatResponse(fallback, "stepora-catalog", false);
    }

    private List<ChatMessageDto> extractRecentHistory(List<ChatMessageDto> rawHistory) {
        if (rawHistory == null || rawHistory.isEmpty()) {
            return List.of();
        }
        List<ChatMessageDto> result = new ArrayList<>();
        int start = Math.max(0, rawHistory.size() - 8);
        for (int i = start; i < rawHistory.size(); i++) {
            ChatMessageDto msg = rawHistory.get(i);
            if (msg != null && msg.getRole() != null && msg.getContent() != null && !msg.getContent().isBlank()) {
                result.add(msg);
            }
        }
        return result;
    }

    private String callGeminiIfConfigured(String systemPrompt, List<ChatMessageDto> history, String userMessage) {
        if (isBlank(geminiApiKey)) {
            return null;
        }
        try {
            String model = isBlank(geminiModel) ? "gemini-2.5-flash" : geminiModel.trim();
            URI uri = URI.create(String.format(GEMINI_ENDPOINT_TEMPLATE, model));

            List<Map<String, Object>> contents = new ArrayList<>();
            for (ChatMessageDto msg : history) {
                String role = "assistant".equalsIgnoreCase(msg.getRole()) ? "model" : "user";
                contents.add(Map.of(
                        "role", role,
                        "parts", List.of(Map.of("text", msg.getContent()))
                ));
            }
            contents.add(Map.of(
                    "role", "user",
                    "parts", List.of(Map.of("text", userMessage))
            ));

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("system_instruction", Map.of("parts", List.of(Map.of("text", systemPrompt))));
            payload.put("contents", contents);
            payload.put("generationConfig", Map.of("temperature", 0.4, "maxOutputTokens", 450));

            HttpRequest httpRequest = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(25))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", geminiApiKey.trim())
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Gemini API returned HTTP {}", response.statusCode());
                return null;
            }

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode parts = root.path("candidates").path(0).path("content").path("parts");
            if (parts.isArray() && !parts.isEmpty()) {
                StringBuilder text = new StringBuilder();
                for (JsonNode part : parts) {
                    String chunk = part.path("text").asText("");
                    if (!chunk.isEmpty()) {
                        text.append(chunk);
                    }
                }
                String reply = text.toString().trim();
                if (!reply.isEmpty()) {
                    return reply;
                }
            }
            log.warn("Gemini API returned an empty candidate response.");
        } catch (Exception ex) {
            log.warn("Gemini AI request failed: {}", ex.getMessage());
        }
        return null;
    }

    private String callOpenAiCompatibleIfConfigured(String systemPrompt, List<ChatMessageDto> history, String userMessage) {
        if (isBlank(openAiApiKey) || isBlank(openAiBaseUrl)) {
            return null;
        }
        try {
            List<Map<String, String>> messages = buildOpenAiMessages(systemPrompt, history, userMessage);
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("model", isBlank(openAiModel) ? "llama-3.3-70b-versatile" : openAiModel.trim());
            payload.put("messages", messages);
            payload.put("temperature", 0.4);
            payload.put("max_tokens", 450);

            HttpRequest httpRequest = HttpRequest.newBuilder(URI.create(openAiBaseUrl.trim()))
                    .timeout(Duration.ofSeconds(25))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + openAiApiKey.trim())
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("OpenAI-compatible AI API returned HTTP {}", response.statusCode());
                return null;
            }

            JsonNode root = objectMapper.readTree(response.body());
            String content = root.path("choices").path(0).path("message").path("content").asText("").trim();
            if (!content.isEmpty()) {
                return content;
            }
            log.warn("OpenAI-compatible AI API returned an empty message.");
        } catch (Exception ex) {
            log.warn("OpenAI-compatible AI request failed: {}", ex.getMessage());
        }
        return null;
    }

    private String callOllamaIfConfigured(String systemPrompt, List<ChatMessageDto> history, String userMessage) {
        if (isBlank(ollamaBaseUrl)) {
            return null;
        }
        try {
            String base = ollamaBaseUrl.trim().replaceAll("/+$", "");
            List<Map<String, String>> messages = buildOpenAiMessages(systemPrompt, history, userMessage);
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("model", isBlank(ollamaModel) ? "llama3.2" : ollamaModel.trim());
            payload.put("messages", messages);
            payload.put("stream", false);

            HttpRequest httpRequest = HttpRequest.newBuilder(URI.create(base + "/api/chat"))
                    .timeout(Duration.ofSeconds(45))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Ollama returned HTTP {} from {}", response.statusCode(), base);
                return null;
            }

            JsonNode root = objectMapper.readTree(response.body());
            String content = root.path("message").path("content").asText("").trim();
            if (!content.isEmpty()) {
                return content;
            }
        } catch (Exception ex) {
            log.warn("Ollama unavailable at {}: {}", ollamaBaseUrl, ex.getMessage());
        }
        return null;
    }

    private List<Map<String, String>> buildOpenAiMessages(
            String systemPrompt,
            List<ChatMessageDto> history,
            String userMessage
    ) {
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        for (ChatMessageDto msg : history) {
            String role = "assistant".equalsIgnoreCase(msg.getRole()) ? "assistant" : "user";
            messages.add(Map.of("role", role, "content", msg.getContent()));
        }
        messages.add(Map.of("role", "user", "content", userMessage));
        return messages;
    }

    private String buildSystemPrompt(List<Product> products) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are Stepora AI, a helpful, concise shopping assistant for the Stepora Footwear online shoe store.\n");
        sb.append("Brand quote: \"Style Begins from the Ground Up, and Every Step You Take Reflects Confidence.\"\n");
        sb.append("Available UK sizes for all shoes: UK 6, UK 7, UK 8, UK 9, UK 10, UK 11.\n");
        sb.append("Currency: INR (₹). Payments are processed via Razorpay. Customers can track orders in My Orders & Order Tracking.\n");
        sb.append("Only recommend shoes from the live Stepora catalog below. Include prices in INR (₹) and keep replies friendly and concise.\n\n");
        sb.append("LIVE CATALOG:\n");
        for (Product p : products) {
            String cat = p.getCategory() != null ? p.getCategory().getCategoryName() : "Footwear";
            sb.append(String.format("- %s by %s | Category: %s | Price: ₹%s | Stock: %d\n",
                    p.getName(), p.getBrand(), cat, p.getPrice(), p.getStock()));
        }
        return sb.toString();
    }

    private String buildSmartCatalogFallback(String userMessage, List<Product> products) {
        String q = userMessage.toLowerCase(Locale.ROOT).trim();
        if (q.isEmpty() || isGreeting(q)) {
            return buildGreetingReply(products);
        }

        if (containsAny(q, "size", "sizes", "uk ", "uk6", "uk7", "uk8", "uk9", "uk10", "uk11", "fit")) {
            return "Stepora Footwear offers UK sizes **UK 6, UK 7, UK 8, UK 9, UK 10, and UK 11** across our catalog.\n\n"
                    + "Click any shoe card to open the **Product Details** inspector and pick your UK size before clicking **Add to Cart**.";
        }

        if (containsAny(q, "razorpay", "payment", "pay ", "checkout", "wallet", "upi", "card")) {
            return "You can pay securely in INR (₹) through **Razorpay Checkout**:\n"
                    + "• Add shoes (with your UK size) to the **Shopping Cart**.\n"
                    + "• Click **Proceed to Checkout** to complete payment via Razorpay.\n"
                    + "• View your verified receipts anytime under **Payments** (`/user/payments`).";
        }

        if (containsAny(q, "track", "tracking", "order", "orders", "delivery", "shipping")) {
            return "Once checkout succeeds, your order appears in **My Orders** and **Order Tracking**, showing live status progression (**Confirmed → Processing → Delivered**) along with your Razorpay payment ID.";
        }

        if (containsAny(q, "password", "otp", "forgot", "reset account")) {
            return "To recover your password, click **Forgot Password?** on the Customer or Admin Login screen. Enter your registered email to receive a 6-digit OTP (valid for 5 minutes) and set a new password.";
        }

        BigDecimal maxPrice = extractPrice(MAX_PRICE_PATTERN, q);
        BigDecimal minPrice = extractPrice(MIN_PRICE_PATTERN, q);
        boolean sortCheapest = containsAny(q, "cheap", "cheapest", "lowest", "budget", "affordable", "economical");
        boolean sortPremium = containsAny(q, "expensive", "highest", "premium", "luxury");
        boolean onlyInStock = containsAny(q, "in stock", "available", "stock");

        List<String> keywords = extractKeywords(q);
        List<ProductScore> ranked = rankMatchingProducts(products, keywords, maxPrice, minPrice, onlyInStock, sortCheapest, sortPremium);

        StringBuilder sb = new StringBuilder();
        if (!ranked.isEmpty()) {
            sb.append("Here are matching shoes from Stepora");
            if (maxPrice != null) {
                sb.append(" under ₹").append(maxPrice.stripTrailingZeros().toPlainString());
            }
            sb.append(":\n\n");
            int limit = Math.min(4, ranked.size());
            for (int i = 0; i < limit; i++) {
                Product p = ranked.get(i).product();
                String cat = p.getCategory() != null ? p.getCategory().getCategoryName() : "Footwear";
                String stockLabel = (p.getStock() != null && p.getStock() > 0)
                        ? "In stock (" + p.getStock() + ")"
                        : "Out of stock";
                sb.append("• ").append(p.getName())
                        .append(" (").append(p.getBrand()).append(" — ").append(cat).append(")")
                        .append(" • ₹").append(p.getPrice())
                        .append(" • ").append(stockLabel).append("\n");
            }
            sb.append("\nAll styles come in UK 6–11. Click any shoe in the catalog to inspect details and add to cart!");
            return sb.toString().trim();
        }

        if (!products.isEmpty()) {
            sb.append("I couldn't find an exact match for that filter, so here are popular in-stock Stepora picks:\n\n");
            int added = 0;
            for (Product p : products) {
                if (p.getStock() != null && p.getStock() > 0) {
                    String cat = p.getCategory() != null ? p.getCategory().getCategoryName() : "Footwear";
                    sb.append("• ").append(p.getName())
                            .append(" (").append(p.getBrand()).append(" — ").append(cat).append(")")
                            .append(" • ₹").append(p.getPrice()).append("\n");
                    added++;
                    if (added == 4) {
                        break;
                    }
                }
            }
            if (added > 0) {
                sb.append("\nTry asking by brand (Nike, Adidas, Puma, Clarks, Woodland), category, or budget (e.g. \"Running shoes under 4000\").");
                return sb.toString().trim();
            }
        }

        return "Browse our live footwear catalog on the left to explore Sneakers, Running Shoes, Formal Shoes, Sandals & Slippers, and Boots in UK sizes 6–11.";
    }

    private String buildGreetingReply(List<Product> products) {
        Set<String> categories = new LinkedHashSet<>();
        for (Product p : products) {
            if (p.getCategory() != null && p.getCategory().getCategoryName() != null) {
                categories.add(p.getCategory().getCategoryName());
            }
        }
        String catSummary = categories.isEmpty()
                ? "Sneakers, Running Shoes, Formal Shoes, Sandals & Slippers, Boots"
                : String.join(", ", categories);
        return "Hi! Welcome to **Stepora AI** 👟 We currently have **" + products.size()
                + " active shoes** across: " + catSummary + ".\n\n"
                + "Try asking:\n"
                + "• \"Best running shoes under ₹4000\"\n"
                + "• \"Nike shoes in stock\"\n"
                + "• \"Available UK sizes?\"\n"
                + "• \"Formal leather shoes\"";
    }

    private List<ProductScore> rankMatchingProducts(
            List<Product> products,
            List<String> keywords,
            BigDecimal maxPrice,
            BigDecimal minPrice,
            boolean onlyInStock,
            boolean sortCheapest,
            boolean sortPremium
    ) {
        List<ProductScore> scored = new ArrayList<>();
        boolean hasFilter = !keywords.isEmpty() || maxPrice != null || minPrice != null || sortCheapest || sortPremium || onlyInStock;
        if (!hasFilter) {
            return List.of();
        }

        for (Product p : products) {
            if (onlyInStock && (p.getStock() == null || p.getStock() <= 0)) {
                continue;
            }
            if (maxPrice != null && p.getPrice() != null && p.getPrice().compareTo(maxPrice) > 0) {
                continue;
            }
            if (minPrice != null && p.getPrice() != null && p.getPrice().compareTo(minPrice) < 0) {
                continue;
            }

            int score = scoreProduct(p, keywords);
            if (keywords.isEmpty() || score > 0) {
                scored.add(new ProductScore(p, score));
            }
        }

        Comparator<ProductScore> comparator = Comparator
                .comparingInt((ProductScore ps) -> (ps.product().getStock() != null && ps.product().getStock() > 0) ? 1 : 0)
                .reversed()
                .thenComparing(Comparator.comparingInt(ProductScore::score).reversed());

        if (sortCheapest) {
            comparator = comparator.thenComparing(ps -> ps.product().getPrice(), Comparator.nullsLast(Comparator.naturalOrder()));
        } else if (sortPremium) {
            comparator = comparator.thenComparing(ps -> ps.product().getPrice(), Comparator.nullsLast(Comparator.reverseOrder()));
        }

        scored.sort(comparator);
        return scored;
    }

    private int scoreProduct(Product p, List<String> keywords) {
        if (keywords.isEmpty()) {
            return 1;
        }
        String brand = p.getBrand() != null ? p.getBrand().toLowerCase(Locale.ROOT) : "";
        String name = p.getName() != null ? p.getName().toLowerCase(Locale.ROOT) : "";
        String cat = p.getCategory() != null && p.getCategory().getCategoryName() != null
                ? p.getCategory().getCategoryName().toLowerCase(Locale.ROOT) : "";
        String desc = p.getDescription() != null ? p.getDescription().toLowerCase(Locale.ROOT) : "";

        int score = 0;
        for (String kw : keywords) {
            if (brand.contains(kw)) score += 5;
            if (cat.contains(kw)) score += 4;
            if (name.contains(kw)) score += 3;
            if (desc.contains(kw)) score += 1;
        }
        return score;
    }

    private List<String> extractKeywords(String q) {
        String normalized = q.replaceAll("[^a-z0-9\\s]", " ");
        Set<String> tokens = new LinkedHashSet<>();
        for (String raw : normalized.split("\\s+")) {
            if (raw.length() < 2 || STOP_WORDS.contains(raw) || raw.matches("\\d+")) {
                continue;
            }
            tokens.add(mapSynonym(raw));
        }
        return new ArrayList<>(tokens);
    }

    private String mapSynonym(String token) {
        return switch (token) {
            case "sneaker", "casual", "streetwear" -> "sneakers";
            case "run", "runner", "jog", "jogging", "marathon", "sport", "sports", "gym" -> "running";
            case "office", "dress", "oxford", "oxfords", "loafer", "loafers", "derby", "brogue" -> "formal";
            case "sandal", "sandals", "slipper", "slippers", "slide", "slides", "flip", "flop", "clog", "clogs" -> "sandals";
            case "boot", "chelsea", "hiking", "ankle" -> "boots";
            default -> token;
        };
    }

    private BigDecimal extractPrice(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        if (!matcher.find()) {
            return null;
        }
        try {
            BigDecimal amount = new BigDecimal(matcher.group(1).replace(",", ""));
            return amount.compareTo(BigDecimal.valueOf(50)) >= 0 ? amount : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private boolean isGreeting(String q) {
        return q.matches("^(hi|hello|hey|hii|hola|yo|help|good\\s+(morning|afternoon|evening)|who\\s+are\\s+you|what\\s+can\\s+you\\s+do)[!.?\\s]*$");
    }

    private boolean containsAny(String text, String... needles) {
        for (String needle : needles) {
            if (text.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private boolean isBlank(String val) {
        return val == null || val.isBlank();
    }

    private record ProductScore(Product product, int score) {}
}
