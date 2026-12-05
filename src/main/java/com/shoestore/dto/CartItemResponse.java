package com.shoestore.dto;

import java.math.BigDecimal;

public class CartItemResponse {
    private Integer cartItemId;
    private Integer productId;
    private String name;
    private String brand;
    private String image;
    private String size;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal itemTotal;

    public CartItemResponse() {}

    public CartItemResponse(Integer cartItemId, Integer productId, String name, String brand, String image, String size, BigDecimal price, Integer quantity, BigDecimal itemTotal) {
        this.cartItemId = cartItemId;
        this.productId = productId;
        this.name = name;
        this.brand = brand;
        this.image = image;
        this.size = size;
        this.price = price;
        this.quantity = quantity;
        this.itemTotal = itemTotal;
    }

    public static CartItemResponseBuilder builder() {
        return new CartItemResponseBuilder();
    }

    public static class CartItemResponseBuilder {
        private Integer cartItemId;
        private Integer productId;
        private String name;
        private String brand;
        private String image;
        private String size;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal itemTotal;

        public CartItemResponseBuilder cartItemId(Integer cartItemId) { this.cartItemId = cartItemId; return this; }
        public CartItemResponseBuilder productId(Integer productId) { this.productId = productId; return this; }
        public CartItemResponseBuilder name(String name) { this.name = name; return this; }
        public CartItemResponseBuilder brand(String brand) { this.brand = brand; return this; }
        public CartItemResponseBuilder image(String image) { this.image = image; return this; }
        public CartItemResponseBuilder size(String size) { this.size = size; return this; }
        public CartItemResponseBuilder price(BigDecimal price) { this.price = price; return this; }
        public CartItemResponseBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public CartItemResponseBuilder itemTotal(BigDecimal itemTotal) { this.itemTotal = itemTotal; return this; }

        public CartItemResponse build() {
            return new CartItemResponse(cartItemId, productId, name, brand, image, size, price, quantity, itemTotal);
        }
    }

    public Integer getCartItemId() { return cartItemId; }
    public void setCartItemId(Integer cartItemId) { this.cartItemId = cartItemId; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public BigDecimal getItemTotal() { return itemTotal; }
    public void setItemTotal(BigDecimal itemTotal) { this.itemTotal = itemTotal; }
}
