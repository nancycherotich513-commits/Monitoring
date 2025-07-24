package com.quicksight.auth.repo;

import com.quicksight.auth.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailAndIsDeletedFalse(String email);

    boolean existsByEmailAndIsDeletedFalse(
            @NotBlank(message = "Email is required")
            @Email(message = "Email should be valid") String email
    );

    List<User> findByIsDeletedFalse();
}

