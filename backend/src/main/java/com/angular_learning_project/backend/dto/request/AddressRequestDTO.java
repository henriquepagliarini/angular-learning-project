package com.angular_learning_project.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequestDTO(
                @NotBlank(message = "Campo 'recipientName' é obrigatório.") String recipientName,

                @NotBlank(message = "Campo 'contactPhone' é obrigatório.") @Pattern(regexp = "\\d{10,11}", message = "Telefone deve conter apenas números (10 ou 11 dígitos: 1181224343 ou 11994562323") String contactPhone,

                @NotBlank(message = "Campo 'cep' é obrigatório.") @Pattern(regexp = "\\d{8}", message = "CEP deve conter exatamente 8 dígitos numéricos") String cep,

                @NotBlank(message = "Campo 'state' é obrigatório.") @Pattern(regexp = "[A-Za-z]{2}", message = "UF deve ter 2 letras") String state,

                @NotBlank(message = "Campo 'city' é obrigatório.") String city,

                @NotBlank(message = "Campo 'district' é obrigatório.") String district,

                @NotBlank(message = "Campo 'street' é obrigatório.") String street,

                @Size(max = 10) String number,

                @Size(max = 30) String buildingComplement,

                Boolean isDefault) {
}
