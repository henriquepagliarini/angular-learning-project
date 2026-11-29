package com.angular_learning_project.backend.dto.response;

public record UserResponseDTO(
        Long id,
        String email,
        String nickname,
        String name,
        String phone) {
}
