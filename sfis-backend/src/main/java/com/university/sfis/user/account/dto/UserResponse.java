package com.university.sfis.user.account.dto;

import com.university.sfis.user.account.entity.User;

public record UserResponse(Long id, String email, String fullName, String role, String status) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().getName().name(),
                user.getStatus().name());
    }
}
