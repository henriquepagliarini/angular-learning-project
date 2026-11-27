package com.angular_learning_project.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.angular_learning_project.backend.model.User;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);

    List<User> findAllByOrderByIdAsc();

}
