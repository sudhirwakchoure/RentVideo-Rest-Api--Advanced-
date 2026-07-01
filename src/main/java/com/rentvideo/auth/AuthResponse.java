package com.rentvideo.auth;

import com.rentvideo.user.Role;

public record AuthResponse(String token, String tokenType, long expiresIn, String email, Role role) {
}
