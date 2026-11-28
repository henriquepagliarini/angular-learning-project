package com.angular_learning_project.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthRequestDTO(
        @NotBlank(message = "O email é obrigatório.") @Email(message = "Forneça um email válido.") String email,

        @NotBlank(message = "A senha é obrigatória.") String password) {
}