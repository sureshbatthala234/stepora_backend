package com.shoestore.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shoestore.dto.ChatRequest;
import com.shoestore.dto.ChatResponse;
import com.shoestore.entity.Category;
import com.shoestore.entity.Product;
import com.shoestore.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChatServiceTest {

    private ProductRepository productRepository;
    private ChatService chatService;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        chatService = new ChatService(productRepository, new ObjectMapper());
        // Disable remote calls in unit test so smart catalog fallback is exercised deterministically
        ReflectionTestUtils.setField(chatService, "geminiApiKey", "");
        ReflectionTestUtils.setField(chatService, "openAiApiKey", "");
        ReflectionTestUtils.setField(chatService, "ollamaBaseUrl", "");

        Category sneakers = new Category();
        sneakers.setCategoryId(1);
        sneakers.setCategoryName("Sneakers");

        Category running = new Category();
        running.setCategoryId(2);
        running.setCategoryName("Running Shoes");

        Product p1 = Product.builder()
                .productId(1)
                .name("Air Pulse Runner")
                .brand("Nike")
                .description("Breathable lightweight running shoe")
                .price(new BigDecimal("3499.00"))
                .stock(12)
                .category(running)
                .isActive(true)
                .build();

        Product p2 = Product.builder()
                .productId(2)
                .name("Court Classic White")
                .brand("Puma")
                .description("Everyday casual sneakers")
                .price(new BigDecimal("2999.00"))
                .stock(8)
                .category(sneakers)
                .isActive(true)
                .build();

        Product p3 = Product.builder()
                .productId(3)
                .name("Pro Carbon Racer")
                .brand("Adidas")
                .description("Marathon speed running shoe")
                .price(new BigDecimal("7999.00"))
                .stock(5)
                .category(running)
                .isActive(true)
                .build();

        when(productRepository.findByIsActiveTrue(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(p1, p2, p3)));
    }

    @Test
    void smartCatalogFallbackNeverExposesLocalhostOllamaError() {
        ChatRequest req = new ChatRequest();
        req.setMessage("Best running shoes under 4000?");

        ChatResponse res = chatService.chat(req);

        assertThat(res.isOllamaConnected()).isFalse();
        assertThat(res.getReply())
                .doesNotContain("Ollama is not running yet")
                .doesNotContain("localhost:11434")
                .contains("Air Pulse Runner")
                .doesNotContain("Pro Carbon Racer");
    }

    @Test
    void smartCatalogFallbackHandlesSizesAndGreeting() {
        ChatRequest sizeReq = new ChatRequest();
        sizeReq.setMessage("Available UK sizes?");
        ChatResponse sizeRes = chatService.chat(sizeReq);
        assertThat(sizeRes.getReply()).contains("UK 6").contains("UK 11");

        ChatRequest hiReq = new ChatRequest();
        hiReq.setMessage("hello");
        ChatResponse hiRes = chatService.chat(hiReq);
        assertThat(hiRes.getReply()).contains("Stepora AI").contains("3 active shoes");
    }
}
