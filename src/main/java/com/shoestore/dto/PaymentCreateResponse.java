package com.shoestore.dto;

import java.math.BigDecimal;

public class PaymentCreateResponse {
    private String orderId;
    private String razorpayOrderId;
    private BigDecimal amount;
    private Long amountInPaise;
    private String currency;
    private String keyId;

    public PaymentCreateResponse() {}

    public PaymentCreateResponse(String orderId, String razorpayOrderId, BigDecimal amount, Long amountInPaise, String currency, String keyId) {
        this.orderId = orderId;
        this.razorpayOrderId = razorpayOrderId;
        this.amount = amount;
        this.amountInPaise = amountInPaise;
        this.currency = currency;
        this.keyId = keyId;
    }

    public static PaymentCreateResponseBuilder builder() {
        return new PaymentCreateResponseBuilder();
    }

    public static class PaymentCreateResponseBuilder {
        private String orderId;
        private String razorpayOrderId;
        private BigDecimal amount;
        private Long amountInPaise;
        private String currency;
        private String keyId;

        public PaymentCreateResponseBuilder orderId(String orderId) { this.orderId = orderId; return this; }
        public PaymentCreateResponseBuilder razorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; return this; }
        public PaymentCreateResponseBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public PaymentCreateResponseBuilder amountInPaise(Long amountInPaise) { this.amountInPaise = amountInPaise; return this; }
        public PaymentCreateResponseBuilder currency(String currency) { this.currency = currency; return this; }
        public PaymentCreateResponseBuilder keyId(String keyId) { this.keyId = keyId; return this; }

        public PaymentCreateResponse build() {
            return new PaymentCreateResponse(orderId, razorpayOrderId, amount, amountInPaise, currency, keyId);
        }
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getRazorpayOrderId() { return razorpayOrderId; }
    public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Long getAmountInPaise() { return amountInPaise; }
    public void setAmountInPaise(Long amountInPaise) { this.amountInPaise = amountInPaise; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getKeyId() { return keyId; }
    public void setKeyId(String keyId) { this.keyId = keyId; }
}
