package com.shoestore.dto;

import java.math.BigDecimal;

public class OrderItemResponse {
    private Integer itemId;
    private Integer productId;
    private String productName;
    private String firstImage;
    private String size;
    private Integer quantity;
    private BigDecimal pricePerUnit;
    private BigDecimal totalPrice;

    public OrderItemResponse() {}

    public OrderItemResponse(Integer itemId, Integer productId, String productName, String firstImage, String size, Integer quantity, BigDecimal pricePerUnit, BigDecimal totalPrice) {
        this.itemId = itemId;
        this.productId = productId;
        this.productName = productName;
        this.firstImage = firstImage;
        this.size = size;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
        this.totalPrice = totalPrice;
    }

    public static OrderItemResponseBuilder builder() {
        return new OrderItemResponseBuilder();
    }

    public static class OrderItemResponseBuilder {
        private Integer itemId;
        private Integer productId;
        private String productName;
        private String firstImage;
        private String size;
        private Integer quantity;
        private BigDecimal pricePerUnit;
        private BigDecimal totalPrice;

        public OrderItemResponseBuilder itemId(Integer itemId) { this.itemId = itemId; return this; }
        public OrderItemResponseBuilder productId(Integer productId) { this.productId = productId; return this; }
        public OrderItemResponseBuilder productName(String productName) { this.productName = productName; return this; }
        public OrderItemResponseBuilder firstImage(String firstImage) { this.firstImage = firstImage; return this; }
        public OrderItemResponseBuilder size(String size) { this.size = size; return this; }
        public OrderItemResponseBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public OrderItemResponseBuilder pricePerUnit(BigDecimal pricePerUnit) { this.pricePerUnit = pricePerUnit; return this; }
        public OrderItemResponseBuilder totalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; return this; }

        public OrderItemResponse build() {
            return new OrderItemResponse(itemId, productId, productName, firstImage, size, quantity, pricePerUnit, totalPrice);
        }
    }

    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getFirstImage() { return firstImage; }
    public void setFirstImage(String firstImage) { this.firstImage = firstImage; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public BigDecimal getPricePerUnit() { return pricePerUnit; }
    public void setPricePerUnit(BigDecimal pricePerUnit) { this.pricePerUnit = pricePerUnit; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
}
