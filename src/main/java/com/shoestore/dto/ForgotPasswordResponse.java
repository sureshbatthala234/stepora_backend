package com.shoestore.dto;

public class ForgotPasswordResponse {
    private boolean success;
    private String message;
    private String resetCode;

    public ForgotPasswordResponse() {}

    public ForgotPasswordResponse(boolean success, String message, String resetCode) {
        this.success = success;
        this.message = message;
        this.resetCode = resetCode;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getResetCode() { return resetCode; }
    public void setResetCode(String resetCode) { this.resetCode = resetCode; }
}
