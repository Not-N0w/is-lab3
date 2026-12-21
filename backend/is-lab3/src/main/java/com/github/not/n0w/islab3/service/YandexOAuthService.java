package com.github.not.n0w.islab3.service;


import com.github.not.n0w.islab3.model.dto.AuthResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotBlank;

public interface YandexOAuthService {
    record LoginConfig(String clientId, String redirectUri, String state) {}
    record ExchangeRequest(@NotBlank String accessToken, @NotBlank String state) {}

    LoginConfig start(HttpSession session);
    AuthResponse exchange(ExchangeRequest request, HttpSession session);
}
