package com.shoestore.service;

import com.shoestore.dto.*;
import com.shoestore.entity.*;
import com.shoestore.exception.DuplicateResourceException;
import com.shoestore.exception.ForbiddenException;
import com.shoestore.exception.ResourceNotFoundException;
import com.shoestore.exception.UnauthorizedException;
import com.shoestore.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;

@Service
public class AdminService {

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public AdminService(ProductRepository productRepository,
                        ProductImageRepository productImageRepository,
                        CategoryRepository categoryRepository,
                        UserRepository userRepository,
                        OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    private void requireAdmin(User admin) {
        if (admin == null) {
            throw new UnauthorizedException("Authentication required");
        }
        if (admin.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only admin accounts can access admin services");
        }
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAdminProducts(User admin) {
        requireAdmin(admin);
        return productRepository.findActiveByAdminId(admin.getUserId()).stream()
                .map(this::toProductResponse)
                .toList();
    }

    @Transactional
    public ProductResponse addProduct(User admin, AddProductRequest request) {
        requireAdmin(admin);
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));

        Product product = Product.builder()
                .name(request.getName().trim())
                .brand(request.getBrand().trim())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .category(category)
                .isActive(true)
                .build();
        product.setCreatedBy(admin);

        Product saved = productRepository.save(product);

        if (request.getImageUrls() != null && !request.getImageUrls().isEmpty()) {
            for (String url : request.getImageUrls()) {
                if (url != null && !url.trim().isEmpty()) {
                    ProductImage img = ProductImage.builder()
                            .product(saved)
                            .imageUrl(url.trim())
                            .build();
                    productImageRepository.save(img);
                    saved.getImages().add(img);
                }
            }
        }

        return toProductResponse(saved);
    }

    @Transactional
    public ProductResponse updateProduct(User admin, UpdateProductRequest request) {
        requireAdmin(admin);
        Product product = productRepository.findByIdWithImages(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + request.getProductId()));

        verifyProductOwnership(admin, product);

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));

        product.setName(request.getName().trim());
        product.setBrand(request.getBrand().trim());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(category);

        if (request.getImageUrls() != null) {
            product.getImages().clear();
            for (String url : request.getImageUrls()) {
                if (url != null && !url.trim().isEmpty()) {
                    ProductImage img = ProductImage.builder()
                            .product(product)
                            .imageUrl(url.trim())
                            .build();
                    product.getImages().add(img);
                }
            }
        }

        Product updated = productRepository.save(product);
        return toProductResponse(updated);
    }

    @Transactional
    public ApiResponse softDeleteProduct(User admin, Integer productId) {
        requireAdmin(admin);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

        verifyProductOwnership(admin, product);

        product.setIsActive(false);
        productRepository.save(product);
        return new ApiResponse(true, "Product ID " + productId + " successfully soft deleted");
    }

    private void verifyProductOwnership(User admin, Product product) {
        if (product.getCreatedBy() == null || !product.getCreatedBy().getUserId().equals(admin.getUserId())) {
            throw new ForbiddenException("Access denied: you can only manage products that you added");
        }
    }

    private ProductResponse toProductResponse(Product p) {
        String firstImage = (p.getImages() != null && !p.getImages().isEmpty())
                ? p.getImages().get(0).getImageUrl()
                : "";
        return ProductResponse.builder()
                .id(p.getProductId())
                .name(p.getName())
                .brand(p.getBrand())
                .description(p.getDescription())
                .price(p.getPrice())
                .stock(p.getStock())
                .firstImage(firstImage)
                .categoryName(p.getCategory() != null ? p.getCategory().getCategoryName() : "")
                .categoryId(p.getCategory() != null ? p.getCategory().getCategoryId() : null)
                .build();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        return UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    @Transactional
    public UserResponse modifyUser(AdminUserModifyRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + request.getUserId()));

        Optional<User> existingUsername = userRepository.findByUsername(request.getUsername().trim());
        if (existingUsername.isPresent() && !existingUsername.get().getUserId().equals(user.getUserId())) {
            throw new DuplicateResourceException("Username '" + request.getUsername() + "' is already in use");
        }

        Optional<User> existingEmail = userRepository.findByEmail(request.getEmail().trim().toLowerCase());
        if (existingEmail.isPresent() && !existingEmail.get().getUserId().equals(user.getUserId())) {
            throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already in use");
        }

        user.setUsername(request.getUsername().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setRole(request.getRole());

        User updated = userRepository.save(user);

        return UserResponse.builder()
                .userId(updated.getUserId())
                .username(updated.getUsername())
                .email(updated.getEmail())
                .role(updated.getRole().name())
                .createdAt(updated.getCreatedAt())
                .updatedAt(updated.getUpdatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public BusinessReportResponse getDailyReport(User admin, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        return buildBetweenReport(admin, "Daily: " + date, start, end);
    }

    @Transactional(readOnly = true)
    public BusinessReportResponse getMonthlyReport(User admin, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.plusMonths(1).atDay(1).atStartOfDay();
        return buildBetweenReport(admin, "Monthly: " + ym, start, end);
    }

    @Transactional(readOnly = true)
    public BusinessReportResponse getYearlyReport(User admin, int year) {
        LocalDateTime start = LocalDate.of(year, 1, 1).atStartOfDay();
        LocalDateTime end = LocalDate.of(year + 1, 1, 1).atStartOfDay();
        return buildBetweenReport(admin, "Yearly: " + year, start, end);
    }

    private BusinessReportResponse buildBetweenReport(User admin, String period, LocalDateTime start, LocalDateTime end) {
        requireAdmin(admin);
        Long adminId = admin.getUserId();
        BigDecimal revenue = orderRepository.sumRevenueBetweenByAdmin(adminId, start, end);
        Long ordersCount = orderRepository.countOrdersBetweenByAdmin(adminId, start, end);
        Long itemsCount = orderRepository.sumItemsSoldBetweenByAdmin(adminId, start, end);
        List<OrderRepository.CategoryRevenueProjection> catProjections =
                orderRepository.getCategoryRevenueBetweenByAdmin(adminId, start, end);

        Map<String, BigDecimal> catMap = new HashMap<>();
        for (OrderRepository.CategoryRevenueProjection p : catProjections) {
            catMap.put(p.getCategoryName(), p.getRevenue());
        }

        BusinessReportResponse resp = BusinessReportResponse.builder()
                .period(period)
                .totalRevenue(revenue != null ? revenue : BigDecimal.ZERO)
                .numberOfOrders(ordersCount != null ? ordersCount : 0L)
                .itemsSold(itemsCount != null ? itemsCount : 0L)
                .revenueByCategory(catMap)
                .build();
        resp.setActiveUsersCount(userRepository.count());
        return resp;
    }

    @Transactional(readOnly = true)
    public BusinessReportResponse getOverallReport(User admin) {
        requireAdmin(admin);
        Long adminId = admin.getUserId();
        BigDecimal revenue = orderRepository.sumOverallRevenueByAdmin(adminId);
        Long ordersCount = orderRepository.countOverallOrdersByAdmin(adminId);
        Long itemsCount = orderRepository.sumOverallItemsSoldByAdmin(adminId);
        List<OrderRepository.CategoryRevenueProjection> catProjections =
                orderRepository.getOverallCategoryRevenueByAdmin(adminId);

        Map<String, BigDecimal> catMap = new HashMap<>();
        for (OrderRepository.CategoryRevenueProjection p : catProjections) {
            catMap.put(p.getCategoryName(), p.getRevenue());
        }

        BusinessReportResponse resp = BusinessReportResponse.builder()
                .period("Overall Business")
                .totalRevenue(revenue != null ? revenue : BigDecimal.ZERO)
                .numberOfOrders(ordersCount != null ? ordersCount : 0L)
                .itemsSold(itemsCount != null ? itemsCount : 0L)
                .revenueByCategory(catMap)
                .build();
        resp.setActiveUsersCount(userRepository.count());
        return resp;
    }

    @Transactional(readOnly = true)
    public List<AdminOrderResponse> getCurrentOrders(User admin) {
        requireAdmin(admin);
        return orderRepository.findCurrentOrdersForAdmin(admin.getUserId()).stream()
                .map(o -> toScopedAdminOrderResponse(o, admin.getUserId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminOrderResponse> getCompletedOrders(User admin) {
        requireAdmin(admin);
        return orderRepository.findCompletedOrdersForAdmin(admin.getUserId()).stream()
                .map(o -> toScopedAdminOrderResponse(o, admin.getUserId()))
                .toList();
    }

    @Transactional
    public AdminOrderResponse updateOrderStatus(User admin, String orderId, OrderStatus status) {
        requireAdmin(admin);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        boolean ownsItem = order.getItems() != null && order.getItems().stream()
                .anyMatch(it -> it.getProduct() != null
                        && it.getProduct().getCreatedBy() != null
                        && it.getProduct().getCreatedBy().getUserId().equals(admin.getUserId()));

        if (!ownsItem) {
            throw new ForbiddenException("Access denied: this order does not contain your products");
        }

        order.setStatus(status);
        Order saved = orderRepository.save(order);
        return toScopedAdminOrderResponse(saved, admin.getUserId());
    }

    private AdminOrderResponse toScopedAdminOrderResponse(Order order, Long adminId) {
        AdminOrderResponse dto = new AdminOrderResponse();
        dto.setOrderId(order.getOrderId());
        if (order.getUser() != null) {
            dto.setCustomerUsername(order.getUser().getUsername());
            dto.setCustomerEmail(order.getUser().getEmail());
        }
        dto.setStatus(order.getStatus().name());
        dto.setRazorpayOrderId(order.getRazorpayOrderId());
        dto.setRazorpayPaymentId(order.getRazorpayPaymentId());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());

        List<OrderItemResponse> itemDtos = new ArrayList<>();
        int totalQty = 0;
        BigDecimal scopedTotal = BigDecimal.ZERO;

        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                if (item.getProduct() != null
                        && item.getProduct().getCreatedBy() != null
                        && item.getProduct().getCreatedBy().getUserId().equals(adminId)) {
                    totalQty += item.getQuantity() != null ? item.getQuantity() : 0;
                    if (item.getTotalPrice() != null) {
                        scopedTotal = scopedTotal.add(item.getTotalPrice());
                    }
                    itemDtos.add(OrderItemResponse.builder()
                            .itemId(item.getId())
                            .productId(item.getProduct().getProductId())
                            .productName(item.getProduct().getName())
                            .firstImage("")
                            .size(item.getSize())
                            .quantity(item.getQuantity())
                            .pricePerUnit(item.getPricePerUnit())
                            .totalPrice(item.getTotalPrice())
                            .build());
                }
            }
        }
        dto.setItems(itemDtos);
        dto.setTotalQuantity(totalQty);
        dto.setTotalAmount(scopedTotal);
        return dto;
    }
}
