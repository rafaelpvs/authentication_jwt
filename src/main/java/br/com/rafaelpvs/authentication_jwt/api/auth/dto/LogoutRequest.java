package br.com.rafaelpvs.authentication_jwt.api.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(
    @NotBlank String refreshToken) {
}
