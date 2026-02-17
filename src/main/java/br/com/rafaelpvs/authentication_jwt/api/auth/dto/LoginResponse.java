package br.com.rafaelpvs.authentication_jwt.api.auth.dto;

public record LoginResponse(
    String accessToken,
    String tokenType,
    long expiresIn) {
}
