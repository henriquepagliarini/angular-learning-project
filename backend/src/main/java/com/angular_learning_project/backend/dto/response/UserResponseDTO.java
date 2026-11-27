package com.angular_learning_project.backend.dto.response;

import com.angular_learning_project.backend.dto.request.AddressRequestDTO;

public record UserResponseDTO(
                Long id,
                String nome,
                String email,
                AddressRequestDTO address) {
}
