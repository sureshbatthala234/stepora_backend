package com.shoestore.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductDetailResponse {
    private Integer id;
    private String name;
    private String brand;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private Integer categoryId;
    private String categoryName;
    private List<String> images;

    public ProductDetailResponse() {}

    public ProductDetailResponse(Integer id, String name, String brand, String description, BigDecimal price, Integer stock, Integer categoryId, String categoryName, List<String> images) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.images = (images != null) ? images : new ArrayList<>();
    }

    public static ProductDetailResponseBuilder builder() {
        return new ProductDetailResponseBuilder();
    }

    public static class ProductDetailResponseBuilder {
        private Integer id;
        private String name;
        private String brand;
        private String description;
        private BigDecimal price;
        private Integer stock;
        private Integer categoryId;
        private String categoryName;
        private List<String> images = new ArrayList<>();

        public ProductDetailResponseBuilder id(Integer id) { this.id = id; return this; }
        public ProductDetailResponseBuilder name(String name) { this.name = name; return this; }
        public ProductDetailResponseBuilder brand(String brand) { this.brand = brand; return this; }
        public ProductDetailResponseBuilder description(String description) { this.description = description; return this; }
        public ProductDetailResponseBuilder price(BigDecimal price) { this.price = price; return this; }
        public ProductDetailResponseBuilder stock(Integer stock) { this.stock = stock; return this; }
        public ProductDetailResponseBuilder categoryId(Integer categoryId) { this.categoryId = categoryId; return this; }
        public ProductDetailResponseBuilder categoryName(String categoryName) { this.categoryName = categoryName; return this; }
        public ProductDetailResponseBuilder images(List<String> images) { this.images = images; return this; }

        public ProductDetailResponse build() {
            return new ProductDetailResponse(id, name, brand, description, price, stock, categoryId, categoryName, images);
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
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
}
