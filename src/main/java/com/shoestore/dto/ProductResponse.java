package com.shoestore.dto;

import java.math.BigDecimal;

public class ProductResponse {
    private Integer id;
    private String name;
    private String brand;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String firstImage;
    private String categoryName;
    private Integer categoryId;

    public ProductResponse() {}

    public ProductResponse(Integer id, String name, String brand, String description, BigDecimal price, Integer stock, String firstImage, String categoryName, Integer categoryId) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.firstImage = firstImage;
        this.categoryName = categoryName;
        this.categoryId = categoryId;
    }

    public static ProductResponseBuilder builder() {
        return new ProductResponseBuilder();
    }

    public static class ProductResponseBuilder {
        private Integer id;
        private String name;
        private String brand;
        private String description;
        private BigDecimal price;
        private Integer stock;
        private String firstImage;
        private String categoryName;
        private Integer categoryId;

        public ProductResponseBuilder id(Integer id) { this.id = id; return this; }
        public ProductResponseBuilder name(String name) { this.name = name; return this; }
        public ProductResponseBuilder brand(String brand) { this.brand = brand; return this; }
        public ProductResponseBuilder description(String description) { this.description = description; return this; }
        public ProductResponseBuilder price(BigDecimal price) { this.price = price; return this; }
        public ProductResponseBuilder stock(Integer stock) { this.stock = stock; return this; }
        public ProductResponseBuilder firstImage(String firstImage) { this.firstImage = firstImage; return this; }
        public ProductResponseBuilder categoryName(String categoryName) { this.categoryName = categoryName; return this; }
        public ProductResponseBuilder categoryId(Integer categoryId) { this.categoryId = categoryId; return this; }

        public ProductResponse build() {
            return new ProductResponse(id, name, brand, description, price, stock, firstImage, categoryName, categoryId);
        }
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public String getFirstImage() { return firstImage; }
    public void setFirstImage(String firstImage) { this.firstImage = firstImage; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
}
