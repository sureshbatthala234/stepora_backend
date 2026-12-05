package com.shoestore.dto;

public class CategoryResponse {
    private Integer categoryId;
    private String categoryName;

    public CategoryResponse() {}

    public CategoryResponse(Integer categoryId, String categoryName) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public static CategoryResponseBuilder builder() {
        return new CategoryResponseBuilder();
    }

    public static class CategoryResponseBuilder {
        private Integer categoryId;
        private String categoryName;

        public CategoryResponseBuilder categoryId(Integer categoryId) { this.categoryId = categoryId; return this; }
        public CategoryResponseBuilder categoryName(String categoryName) { this.categoryName = categoryName; return this; }

        public CategoryResponse build() {
            return new CategoryResponse(categoryId, categoryName);
        }
    }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
}
