package com.shoestore.dto;

public class ChatResponse {
    private String reply;
    private String model;
    private boolean ollamaConnected;

    public ChatResponse() {}

    public ChatResponse(String reply, String model, boolean ollamaConnected) {
        this.reply = reply;
        this.model = model;
        this.ollamaConnected = ollamaConnected;
    }

    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public boolean isOllamaConnected() { return ollamaConnected; }
    public void setOllamaConnected(boolean ollamaConnected) { this.ollamaConnected = ollamaConnected; }
}
