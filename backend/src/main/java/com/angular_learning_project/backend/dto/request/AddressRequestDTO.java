package com.angular_learning_project.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AddressRequestDTO(
        @NotBlank(message = "Campo 'state' é obrigatório.") String state,

        @NotBlank(message = "Campo 'city' é obrigatório.") String city,

        @NotBlank(message = "Campo 'cep' é obrigatório.") @Pattern(regexp = "\\d{8}", message = "Formato do CEP inválido.") String cep,

        @NotBlank(message = "Campo 'district' é obrigatório.") String district,

        @NotBlank(message = "Campo 'street' é obrigatório.") String street,

        String number,

        String buildingComplement) {
}
