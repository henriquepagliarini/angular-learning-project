package com.angular_learning_project.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.angular_learning_project.backend.dto.request.AddressRequestDTO;
import com.angular_learning_project.backend.dto.response.AddressResponseDTO;
import com.angular_learning_project.backend.exception.AddressLimitExceededException;
import com.angular_learning_project.backend.exception.AddressNotFoundException;
import com.angular_learning_project.backend.model.Address;
import com.angular_learning_project.backend.model.User;
import com.angular_learning_project.backend.repository.AddressRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AddressService {
    private static final int MAX_ADDRESSES_PER_USER = 5;

    private final AddressRepository addressRepository;

    @Transactional(readOnly = true)
    public List<AddressResponseDTO> findAllByUser(User user) {
        return addressRepository.findByUserIdOrderByIsDefaultDescIdAsc(user.getId())
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public AddressResponseDTO findById(Long addressId, User user) {
        Address address = getAddressOwnedByUser(addressId, user.getId());
        return mapToResponseDTO(address);
    }

    @Transactional
    public AddressResponseDTO create(AddressRequestDTO request, User user) {
        long currentCount = addressRepository.countByUserId(user.getId());
        if (currentCount >= MAX_ADDRESSES_PER_USER) {
            throw new AddressLimitExceededException(
                    "Limite de " + MAX_ADDRESSES_PER_USER + "endereços atingido.");
        }
        boolean shouldBeDefault = currentCount == 0 || Boolean.TRUE.equals(request.isDefault());
        if (shouldBeDefault) {
            clearDefaultsAddress(user.getId());
        }

        Address address = new Address();
        address.setUser(user);
        applyDtoToEntity(request, address);
        address.setDefault(shouldBeDefault);

        Address saved = addressRepository.save(address);
        return mapToResponseDTO(saved);
    }

    @Transactional
    public AddressResponseDTO update(Long addressId, AddressRequestDTO request, User user) {
        Address address = getAddressOwnedByUser(addressId, user.getId());

        if (Boolean.TRUE.equals(request.isDefault()) && !address.isDefault()) {
            clearDefaultsAddress(user.getId());
            address.setDefault(true);
        }

        applyDtoToEntity(request, address);
        Address updated = addressRepository.save(address);
        return mapToResponseDTO(updated);
    }

    @Transactional
    public void delete(Long addressId, User user) {
        Address address = getAddressOwnedByUser(addressId, user.getId());
        boolean wasDefault = address.isDefault();

        addressRepository.delete(address);
        if (wasDefault) {
            List<Address> remaining = addressRepository.findByUserIdOrderByIsDefaultDescIdAsc(user.getId());

            if (!remaining.isEmpty()) {
                Address nextDefault = remaining.getFirst();
                nextDefault.setDefault(true);
                addressRepository.save(nextDefault);
            }
        }
    }

    @Transactional
    public AddressResponseDTO setAsDefault(Long addressId, User user) {
        Address address = getAddressOwnedByUser(addressId, user.getId());

        if (!address.isDefault()) {
            clearDefaultsAddress(user.getId());
            address.setDefault(true);
            address = addressRepository.save(address);
        }

        return mapToResponseDTO(address);
    }

    private Address getAddressOwnedByUser(Long addressId, Long userId) {
        return addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new AddressNotFoundException("Endereço não encontrado"));
    }

    private void clearDefaultsAddress(Long userId) {
        List<Address> addresses = addressRepository.findByUserIdOrderByIsDefaultDescIdAsc(userId);

        for (Address addr : addresses) {
            if (addr.isDefault()) {
                addr.setDefault(false);
            }
        }

        addressRepository.saveAll(addresses);
    }

    private void applyDtoToEntity(AddressRequestDTO dto, Address address) {
        address.setRecipientName(dto.recipientName().trim());
        address.setContactPhone(dto.contactPhone());
        address.setCep(dto.cep());
        address.setStreet(dto.street().trim());
        address.setNumber(dto.number() != null ? dto.number().trim() : null);
        address.setBuildingComplement(dto.buildingComplement() != null ? dto.buildingComplement().trim() : null);
        address.setDistrict(dto.district().trim());
        address.setCity(dto.city().trim());
        address.setState(dto.state().toUpperCase());
    }

    private AddressResponseDTO mapToResponseDTO(Address address) {
        return new AddressResponseDTO(
                address.getId(),
                address.getRecipientName(),
                address.getContactPhone(),
                address.getCep(),
                address.getState(),
                address.getCity(),
                address.getDistrict(),
                address.getStreet(),
                address.getNumber(),
                address.getBuildingComplement(),
                address.isDefault());
    }
}
