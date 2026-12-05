package com.shoestore.dto;

public class MeResponse {
    private String username;
    private String role;

    public MeResponse() {}

    public MeResponse(String username, String role) {
        this.username = username;
        this.role = role;
    }

    public static MeResponseBuilder builder() {
        return new MeResponseBuilder();
    }

    public static class MeResponseBuilder {
        private String username;
        private String role;

        public MeResponseBuilder username(String username) { this.username = username; return this; }
        public MeResponseBuilder role(String role) { this.role = role; return this; }

        public MeResponse build() {
            return new MeResponse(username, role);
        }
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
