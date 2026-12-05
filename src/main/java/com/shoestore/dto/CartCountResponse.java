package com.shoestore.dto;

public class CartCountResponse {
    private Integer count;

    public CartCountResponse() {}

    public CartCountResponse(Integer count) {
        this.count = count;
    }

    public static CartCountResponseBuilder builder() {
        return new CartCountResponseBuilder();
    }

    public static class CartCountResponseBuilder {
        private Integer count;

        public CartCountResponseBuilder count(Integer count) { this.count = count; return this; }

        public CartCountResponse build() {
            return new CartCountResponse(count);
        }
    }

    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count; }
}
