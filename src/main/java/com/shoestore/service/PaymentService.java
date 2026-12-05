package com.shoestore.service;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.shoestore.dto.PaymentCreateResponse;
import com.shoestore.dto.PaymentVerifyRequest;
import com.shoestore.dto.PaymentVerifyResponse;
import com.shoestore.entity.*;
import com.shoestore.exception.BadRequestException;
import com.shoestore.exception.ForbiddenException;
import com.shoestore.exception.ResourceNotFoundException;
import com.shoestore.exception.UnauthorizedException;
import com.shoestore.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PaymentService.class);

    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    public PaymentService(CartItemRepository cartItemRepository,
                          OrderRepository orderRepository,
                          OrderItemRepository orderItemRepository,
                          ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
    }

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    private void requireCustomer(User user) {
        if (user == null) {
            throw new UnauthorizedException("Authentication required");
        }
        if (user.getRole() != Role.CUSTOMER) {
            throw new ForbiddenException("Only customer accounts can place or verify orders");
        }
    }

    @Transactional
    public PaymentCreateResponse createOrder(User user) {
        requireCustomer(user);
        // 1. Load user's cart; if empty, return 400
        List<CartItem> cartItems = cartItemRepository.findByUserIdWithProduct(user.getUserId());
        if (cartItems == null || cartItems.isEmpty()) {
            throw new BadRequestException("Checkout not allowed: Cart is empty");
        }

        // 2. Calculate total from database prices
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            if (!product.getIsActive()) {
                throw new BadRequestException("Product '" + product.getName() + "' is no longer active");
            }
            if (item.getQuantity() > product.getStock()) {
                throw new BadRequestException("Requested quantity for '" + product.getName() + "' exceeds stock (" + product.getStock() + ")");
            }
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(itemTotal);
        }

        total = total.setScale(2, RoundingMode.HALF_UP);
        long amountInPaise = total.multiply(new BigDecimal(100)).longValue();

        // Check if an existing PENDING order for this user already exists with matching amount
        Optional<Order> pendingOrderOpt = orderRepository.findTopByUser_UserIdAndStatusOrderByCreatedAtDesc(
                user.getUserId(), OrderStatus.PENDING);

        if (pendingOrderOpt.isPresent()) {
            Order pendingOrder = pendingOrderOpt.get();
            // If created within last 15 minutes and same amount, reuse it
            if (pendingOrder.getCreatedAt() != null &&
                    pendingOrder.getCreatedAt().isAfter(LocalDateTime.now().minusMinutes(15)) &&
                    pendingOrder.getTotalAmount().compareTo(total) == 0 &&
                    pendingOrder.getRazorpayOrderId() != null) {
                log.info("Reusing existing PENDING order: {} for user: {}", pendingOrder.getOrderId(), user.getUsername());
                return PaymentCreateResponse.builder()
                        .orderId(pendingOrder.getOrderId())
                        .razorpayOrderId(pendingOrder.getRazorpayOrderId())
                        .amount(total)
                        .amountInPaise(amountInPaise)
                        .currency("INR")
                        .keyId(keyId)
                        .build();
            }
        }

        // 3. Create a Razorpay order via RazorpayClient
        String customOrderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String razorpayOrderId;

        try {
            RazorpayClient razorpayClient = new RazorpayClient(keyId, keySecret);
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountInPaise);
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", customOrderId);

            com.razorpay.Order rzpOrder = razorpayClient.orders.create(orderRequest);
            razorpayOrderId = rzpOrder.get("id");
            log.info("Created Razorpay Order {} for {}", razorpayOrderId, customOrderId);
        } catch (RazorpayException e) {
            log.error("Razorpay order creation failed: {}", e.getMessage(), e);
            throw new BadRequestException("Failed to initialize payment gateway: " + e.getMessage());
        }

        // 4. Save orders row with status PENDING and razorpay_order_id
        Order order = Order.builder()
                .orderId(customOrderId)
                .user(user)
                .totalAmount(total)
                .status(OrderStatus.PENDING)
                .razorpayOrderId(razorpayOrderId)
                .build();
        orderRepository.save(order);

        // 5. Return response
        return PaymentCreateResponse.builder()
                .orderId(customOrderId)
                .razorpayOrderId(razorpayOrderId)
                .amount(total)
                .amountInPaise(amountInPaise)
                .currency("INR")
                .keyId(keyId)
                .build();
    }

    @Transactional
    public PaymentVerifyResponse verifyPayment(User user, PaymentVerifyRequest request) {
        requireCustomer(user);
        Order order = orderRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with Razorpay order ID: " + request.getRazorpayOrderId()));

        // Ensure order belongs to logged-in user
        if (!order.getUser().getUserId().equals(user.getUserId())) {
            throw new BadRequestException("Unauthorized access to order");
        }

        // 1. Verify the signature using HMAC SHA256 with the key secret
        boolean isValid = verifySignature(request.getRazorpayOrderId(), request.getRazorpayPaymentId(), request.getRazorpaySignature());

        if (isValid) {
            // 2. Mark order SUCCESS, save razorpay_payment_id
            order.setStatus(OrderStatus.SUCCESS);
            order.setRazorpayPaymentId(request.getRazorpayPaymentId());
            orderRepository.save(order);

            // Copy cart into order_items, reduce product stock, clear cart
            List<CartItem> cartItems = cartItemRepository.findByUserIdWithProduct(user.getUserId());
            for (CartItem cartItem : cartItems) {
                Product product = cartItem.getProduct();
                BigDecimal pricePerUnit = product.getPrice();
                BigDecimal itemTotal = pricePerUnit.multiply(BigDecimal.valueOf(cartItem.getQuantity()))
                        .setScale(2, RoundingMode.HALF_UP);

                OrderItem orderItem = OrderItem.builder()
                        .order(order)
                        .product(product)
                        .size(cartItem.getSize())
                        .quantity(cartItem.getQuantity())
                        .pricePerUnit(pricePerUnit)
                        .totalPrice(itemTotal)
                        .build();
                orderItemRepository.save(orderItem);

                // Reduce product stock
                int updatedStock = Math.max(0, product.getStock() - cartItem.getQuantity());
                product.setStock(updatedStock);
                productRepository.save(product);
            }

            // Clear the cart
            cartItemRepository.deleteByUser_UserId(user.getUserId());
            log.info("Payment verified successfully for Order: {}", order.getOrderId());

            return PaymentVerifyResponse.builder()
                    .status("SUCCESS")
                    .orderId(order.getOrderId())
                    .message("Payment verified and order placed successfully!")
                    .build();
        } else {
            // 3. If invalid: mark order FAILED
            order.setStatus(OrderStatus.FAILED);
            orderRepository.save(order);
            log.warn("Payment signature verification failed for Order: {}", order.getOrderId());
            throw new BadRequestException("Payment verification failed: Invalid signature");
        }
    }

    private boolean verifySignature(String orderId, String paymentId, String signature) {
        try {
            String payload = orderId + "|" + paymentId;
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString().equalsIgnoreCase(signature);
        } catch (Exception e) {
            log.error("Error during HMAC signature calculation", e);
            return false;
        }
    }
}
