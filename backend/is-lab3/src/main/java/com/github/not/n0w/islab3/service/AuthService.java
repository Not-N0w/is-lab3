package com.github.not.n0w.islab3.service;

import com.github.not.n0w.islab3.model.dto.AuthResponse;

public interface AuthService {
    AuthResponse authenticate(String username, String password);
    String refreshToken(String refreshToken);
}
