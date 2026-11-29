package com.angular_learning_project.backend.dto.response;

public record AddressResponseDTO(
        Long id,
        String recipientName,
        String contactPhone,
        String cep,
        String state,
        String city,
        String district,
        String street,
        String number,
        String buildingComplement,
        boolean isDefault) {
}
