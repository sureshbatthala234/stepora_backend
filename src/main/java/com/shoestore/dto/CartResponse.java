package com.shoestore.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CartResponse {
    private List<CartItemResponse> items;
    private BigDecimal subtotal;
    private BigDecimal shipping;
    private Integer totalProducts;
    private BigDecimal total;

    public CartResponse() {}

    public CartResponse(List<CartItemResponse> items, BigDecimal subtotal, BigDecimal shipping, Integer totalProducts, BigDecimal total) {
        this.items = (items != null) ? items : new ArrayList<>();
        this.subtotal = subtotal;
        this.shipping = shipping;
        this.totalProducts = totalProducts;
        this.total = total;
    }

    public static CartResponseBuilder builder() {
        return new CartResponseBuilder();
    }

    public static class CartResponseBuilder {
        private List<CartItemResponse> items = new ArrayList<>();
        private BigDecimal subtotal;
        private BigDecimal shipping;
        private Integer totalProducts;
        private BigDecimal total;

        public CartResponseBuilder items(List<CartItemResponse> items) { this.items = items; return this; }
        public CartResponseBuilder subtotal(BigDecimal subtotal) { this.subtotal = subtotal; return this; }
        public CartResponseBuilder shipping(BigDecimal shipping) { this.shipping = shipping; return this; }
        public CartResponseBuilder totalProducts(Integer totalProducts) { this.totalProducts = totalProducts; return this; }
        public CartResponseBuilder total(BigDecimal total) { this.total = total; return this; }

        public CartResponse build() {
            return new CartResponse(items, subtotal, shipping, totalProducts, total);
        }
    }

    public List<CartItemResponse> getItems() { return items; }
    public void setItems(List<CartItemResponse> items) { this.items = items; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getShipping() { return shipping; }
    public void setShipping(BigDecimal shipping) { this.shipping = shipping; }
    public Integer getTotalProducts() { return totalProducts; }
    public void setTotalProducts(Integer totalProducts) { this.totalProducts = totalProducts; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
}
