package com.gofix.dto;

import com.gofix.model.User;
import com.gofix.model.enums.Role;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        Role role
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole()
        );
    }
}
