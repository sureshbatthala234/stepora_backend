package com.shoestore.service;

import com.shoestore.dto.OrderItemResponse;
import com.shoestore.dto.OrderResponse;
import com.shoestore.entity.Order;
import com.shoestore.entity.OrderItem;
import com.shoestore.entity.OrderStatus;
import com.shoestore.entity.Role;
import com.shoestore.entity.User;
import com.shoestore.exception.ForbiddenException;
import com.shoestore.exception.ResourceNotFoundException;
import com.shoestore.exception.UnauthorizedException;
import com.shoestore.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    private void requireCustomer(User user) {
        if (user == null) {
            throw new UnauthorizedException("Authentication required");
        }
        if (user.getRole() != Role.CUSTOMER) {
            throw new ForbiddenException("Only customer accounts can access order services");
        }
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getUserOrders(User user) {
        requireCustomer(user);
        List<Order> orders = orderRepository.findSuccessOrdersByUserWithItems(user.getUserId(), OrderStatus.SUCCESS);
        return orders.stream().map(this::toOrderResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(User user, String orderId) {
        requireCustomer(user);
        Order order = orderRepository.findByOrderIdAndUser_UserId(orderId, user.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        return toOrderResponse(order);
    }

    public OrderResponse toOrderResponse(Order order) {
        List<OrderItemResponse> itemResponses = new ArrayList<>();
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                String firstImg = "";
                if (item.getProduct() != null && item.getProduct().getImages() != null && !item.getProduct().getImages().isEmpty()) {
                    firstImg = item.getProduct().getImages().get(0).getImageUrl();
                }

                itemResponses.add(OrderItemResponse.builder()
                        .itemId(item.getId())
                        .productId(item.getProduct() != null ? item.getProduct().getProductId() : null)
                        .productName(item.getProduct() != null ? item.getProduct().getName() : "Shoe Product")
                        .firstImage(firstImg)
                        .size(item.getSize())
                        .quantity(item.getQuantity())
                        .pricePerUnit(item.getPricePerUnit()) // Historic price
                        .totalPrice(item.getTotalPrice())
                        .build());
            }
        }

        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .razorpayOrderId(order.getRazorpayOrderId())
                .razorpayPaymentId(order.getRazorpayPaymentId())
                .createdAt(order.getCreatedAt())
                .items(itemResponses)
                .build();
    }
}
