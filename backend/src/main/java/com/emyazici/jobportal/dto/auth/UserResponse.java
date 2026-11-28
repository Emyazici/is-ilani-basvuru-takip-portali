package com.emyazici.jobportal.dto.auth;

import com.emyazici.jobportal.entity.Role;
import com.emyazici.jobportal.entity.User;

public record UserResponse(Long id, String email, String fullName, Role role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole());
    }
}
