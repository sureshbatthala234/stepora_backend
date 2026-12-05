package com.shoestore.service;

import com.shoestore.dto.*;
import com.shoestore.entity.CartItem;
import com.shoestore.entity.Product;
import com.shoestore.entity.Role;
import com.shoestore.entity.User;
import com.shoestore.exception.BadRequestException;
import com.shoestore.exception.ForbiddenException;
import com.shoestore.exception.ResourceNotFoundException;
import com.shoestore.exception.UnauthorizedException;
import com.shoestore.repository.CartItemRepository;
import com.shoestore.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CartService.class);

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    private void requireCustomer(User user) {
        if (user == null) {
            throw new UnauthorizedException("Authentication required");
        }
        if (user.getRole() != Role.CUSTOMER) {
            throw new ForbiddenException("Only customer accounts can access cart services");
        }
    }

    @Transactional
    public CartResponse addToCart(User user, AddToCartRequest request) {
        requireCustomer(user);
        Product product = productRepository.findByProductIdAndIsActiveTrue(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Active product not found with id: " + request.getProductId()));

        if (product.getStock() <= 0) {
            throw new BadRequestException("Product is out of stock");
        }

        Optional<CartItem> existingOpt = cartItemRepository.findByUser_UserIdAndProduct_ProductIdAndSize(
                user.getUserId(), product.getProductId(), request.getSize());

        int newQuantity = request.getQuantity();
        if (existingOpt.isPresent()) {
            CartItem existing = existingOpt.get();
            newQuantity = existing.getQuantity() + request.getQuantity();
            if (newQuantity > product.getStock()) {
                throw new BadRequestException("Cannot add more than available stock (" + product.getStock() + ")");
            }
            existing.setQuantity(newQuantity);
            cartItemRepository.save(existing);
        } else {
            if (newQuantity > product.getStock()) {
                throw new BadRequestException("Requested quantity exceeds available stock (" + product.getStock() + ")");
            }
            CartItem newItem = CartItem.builder()
                    .user(user)
                    .product(product)
                    .size(request.getSize())
                    .quantity(newQuantity)
                    .build();
            cartItemRepository.save(newItem);
        }

        return getCart(user);
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(User user) {
        requireCustomer(user);
        List<CartItem> items = cartItemRepository.findByUserIdWithProduct(user.getUserId());
        List<CartItemResponse> itemResponses = new ArrayList<>();

        BigDecimal subtotal = BigDecimal.ZERO;
        int totalProducts = 0;

        for (CartItem item : items) {
            Product p = item.getProduct();
            String firstImg = (p.getImages() != null && !p.getImages().isEmpty())
                    ? p.getImages().get(0).getImageUrl()
                    : "";

            BigDecimal itemTotal = p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            subtotal = subtotal.add(itemTotal);
            totalProducts += item.getQuantity();

            itemResponses.add(CartItemResponse.builder()
                    .cartItemId(item.getId())
                    .productId(p.getProductId())
                    .name(p.getName())
                    .brand(p.getBrand())
                    .image(firstImg)
                    .size(item.getSize())
                    .price(p.getPrice())
                    .quantity(item.getQuantity())
                    .itemTotal(itemTotal)
                    .build());
        }

        BigDecimal shipping = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(shipping).setScale(2, RoundingMode.HALF_UP);

        return CartResponse.builder()
                .items(itemResponses)
                .subtotal(subtotal.setScale(2, RoundingMode.HALF_UP))
                .shipping(shipping)
                .totalProducts(totalProducts)
                .total(total)
                .build();
    }

    @Transactional
    public CartResponse updateCartItem(User user, UpdateCartRequest request) {
        requireCustomer(user);
        CartItem cartItem = cartItemRepository.findById(request.getCartItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (!cartItem.getUser().getUserId().equals(user.getUserId())) {
            throw new BadRequestException("Unauthorized access to cart item");
        }

        if (request.getQuantity() < 1) {
            throw new BadRequestException("Quantity must be at least 1");
        }

        if (request.getQuantity() > cartItem.getProduct().getStock()) {
            throw new BadRequestException("Cannot set quantity above available stock (" + cartItem.getProduct().getStock() + ")");
        }

        cartItem.setQuantity(request.getQuantity());
        cartItemRepository.save(cartItem);

        return getCart(user);
    }

    @Transactional
    public CartResponse removeCartItem(User user, Integer cartItemId) {
        requireCustomer(user);
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (!cartItem.getUser().getUserId().equals(user.getUserId())) {
            throw new BadRequestException("Unauthorized access to cart item");
        }

        cartItemRepository.delete(cartItem);
        return getCart(user);
    }

    @Transactional(readOnly = true)
    public CartCountResponse getCartCount(User user) {
        requireCustomer(user);
        Integer count = cartItemRepository.countTotalItemsByUserId(user.getUserId());
        return CartCountResponse.builder().count(count != null ? count : 0).build();
    }
}
