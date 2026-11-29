package com.angular_learning_project.backend.dto.response;

public record AuthResult(
        UserResponseDTO user, String token) {

}
