package com.shoestore.dto;

public class PaymentVerifyResponse {
    private String status;
    private String orderId;
    private String message;

    public PaymentVerifyResponse() {}

    public PaymentVerifyResponse(String status, String orderId, String message) {
        this.status = status;
        this.orderId = orderId;
        this.message = message;
    }

    public static PaymentVerifyResponseBuilder builder() {
        return new PaymentVerifyResponseBuilder();
    }

    public static class PaymentVerifyResponseBuilder {
        private String status;
        private String orderId;
        private String message;

        public PaymentVerifyResponseBuilder status(String status) { this.status = status; return this; }
        public PaymentVerifyResponseBuilder orderId(String orderId) { this.orderId = orderId; return this; }
        public PaymentVerifyResponseBuilder message(String message) { this.message = message; return this; }

        public PaymentVerifyResponse build() {
            return new PaymentVerifyResponse(status, orderId, message);
        }
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
