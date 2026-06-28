package com.securebank.auth.dto;

import com.securebank.user.dto.UserResponse;

public record AuthResponse(String accessToken, String refreshToken, String tokenType, UserResponse user) {
}
