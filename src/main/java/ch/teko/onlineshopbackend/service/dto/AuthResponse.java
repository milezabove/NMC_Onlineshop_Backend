package ch.teko.onlineshopbackend.service.dto;

public class AuthResponse {
    private String token;
    private long expiresInSeconds;
    public AuthResponse(String token, long expiresInSeconds) {
        this.token = token; this.expiresInSeconds = expiresInSeconds;
    }
    public String getToken() { return token; }
    public long getExpiresInSeconds() { return expiresInSeconds; }
}
