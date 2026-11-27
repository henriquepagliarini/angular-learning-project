package com.angular_learning_project.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequestDTO(
        @NotBlank(message = "O nome é obrigatório.") String name,

        @NotBlank(message = "O email é obrigatório.") @Email(message = "Forneça um email válido.") String email,

        @NotBlank(message = "A senha é obrigatória.") @Size(min = 10, message = "A senha deve ter no mínimo 10 caracteres.") String password) {
}
