package com.shoestore.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "cart_items",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_cart_user_product_size", columnNames = {"user_id", "product_id", "size"})
    }
)
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "size", nullable = false, length = 10)
    private String size;

    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;

    public CartItem() {}

    public CartItem(Integer id, User user, Product product, String size, Integer quantity) {
        this.id = id;
        this.user = user;
        this.product = product;
        this.size = size;
        this.quantity = (quantity != null) ? quantity : 1;
    }

    public static CartItemBuilder builder() {
        return new CartItemBuilder();
    }

    public static class CartItemBuilder {
        private Integer id;
        private User user;
        private Product product;
        private String size;
        private Integer quantity = 1;

        public CartItemBuilder id(Integer id) { this.id = id; return this; }
        public CartItemBuilder user(User user) { this.user = user; return this; }
        public CartItemBuilder product(Product product) { this.product = product; return this; }
        public CartItemBuilder size(String size) { this.size = size; return this; }
        public CartItemBuilder quantity(Integer quantity) { this.quantity = quantity; return this; }

        public CartItem build() {
            return new CartItem(id, user, product, size, quantity);
        }
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
