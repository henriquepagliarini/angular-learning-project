package com.angular_learning_project.backend.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Address {
    private String state;
    private String city;
    private String cep;
    private String district;
    private String street;
    private String number;
    private String buildingComplement;
}
