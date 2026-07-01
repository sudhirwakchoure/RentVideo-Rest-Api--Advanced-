package com.rentvideo.auth;

import com.rentvideo.user.Role;

public record UserResponse(Long id, String email, String firstName, String lastName, Role role) {
}
