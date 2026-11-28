package com.angular_learning_project.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.angular_learning_project.backend.dto.request.AddressRequestDTO;
import com.angular_learning_project.backend.dto.request.AuthRequestDTO;
import com.angular_learning_project.backend.dto.request.UserRequestDTO;
import com.angular_learning_project.backend.dto.response.UserResponseDTO;
import com.angular_learning_project.backend.model.Address;
import com.angular_learning_project.backend.model.User;
import com.angular_learning_project.backend.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponseDTO createUser(UserRequestDTO request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email já cadastrado no sistema.");
        }

        User user = new User(
                request.email(),
                request.password(),
                request.name());

        User savedUser = userRepository.save(user);

        return mapToResponseDTO(savedUser);
    }

    public UserResponseDTO auth(AuthRequestDTO request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Email incorreto."));
        if (!user.getPassword().equals(request.password())) {
            throw new IllegalArgumentException("Senha incorreta.");
        }
        return mapToResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO updateAddress(Long id, AddressRequestDTO request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com o ID: " + id));

        if (request == null) {
            throw new IllegalArgumentException("Endereço vazio não será atualizado.");
        }

        Address address = new Address(
                request.state(),
                request.city(),
                request.cep(),
                request.district(),
                request.street(),
                request.number(),
                request.buildingComplement());

        user.setAddress(address);
        System.out.println(user.getName());
        return mapToResponseDTO(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAllByOrderByIdAsc().stream().map(this::mapToResponseDTO).toList();
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado com o ID: " + id));

        return mapToResponseDTO(user);
    }

    private UserResponseDTO mapToResponseDTO(User user) {
        AddressRequestDTO address = null;

        if (user.getAddress() != null) {
            address = new AddressRequestDTO(
                    user.getAddress().getState(),
                    user.getAddress().getCity(),
                    user.getAddress().getCep(),
                    user.getAddress().getDistrict(),
                    user.getAddress().getStreet(),
                    user.getAddress().getNumber(),
                    user.getAddress().getBuildingComplement());
        }
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                address);
    }
}
