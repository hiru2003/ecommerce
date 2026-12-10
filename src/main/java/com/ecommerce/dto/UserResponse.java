package com.ecommerce.dto;

import com.ecommerce.model.UserRole;

public record UserResponse(
        Long id,
        String name,
        String email,
        String address,
        UserRole role
) {
}
