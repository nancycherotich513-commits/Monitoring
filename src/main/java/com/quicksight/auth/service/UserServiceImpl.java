package com.quicksight.auth.service;

import com.quicksight.auth.dto.UserRegistrationDto;
import com.quicksight.auth.dto.UserResponseDto;
import com.quicksight.auth.dto.UserUpdateDto;
import com.quicksight.auth.entity.User;
import com.quicksight.auth.repo.UserRepository;
import com.quicksight.auth.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponseDto createUser(UserRegistrationDto registrationDto) {
        if (userRepository.existsByEmailAndIsDeletedFalse(registrationDto.getEmail())) {
            throw new RuntimeException("User with email " + registrationDto.getEmail() + " already exists");
        }

        User user = User.builder()
                .email(registrationDto.getEmail())
                .password(passwordEncoder.encode(registrationDto.getPassword()))
                .firstName(registrationDto.getFirstName())
                .lastName(registrationDto.getLastName())
                .phoneNumber(registrationDto.getPhoneNumber())
                .role(registrationDto.getRole())
                .build();

        User savedUser = userRepository.save(user);
        log.info("Created new user with ID: {} and role: {}", savedUser.getId(), savedUser.getRole());

        return mapToResponseDto(savedUser);
    }

    @Override
    public UserResponseDto updateUser(Long id, UserUpdateDto updateDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + id ));

        if (updateDto.getEmail() != null && !updateDto.getEmail().equals(user.getEmail()) &&
                userRepository.existsByEmailAndIsDeletedFalse(updateDto.getEmail())) {
            throw new IllegalArgumentException("Email already in use: " + updateDto.getEmail());
        }

        if (updateDto.getEmail() != null) user.setEmail(updateDto.getEmail());
        if (updateDto.getFirstName() != null) user.setFirstName(updateDto.getFirstName());
        if (updateDto.getLastName() != null) user.setLastName(updateDto.getLastName());
        if (updateDto.getPhoneNumber() != null) user.setPhoneNumber(updateDto.getPhoneNumber());
        if (updateDto.getRole() != null) user.setRole(updateDto.getRole());

        User updatedUser = userRepository.save(user);
        return mapToResponseDto(updatedUser);
    }


    @Override
    @Transactional(readOnly = true)
    public Optional<UserUpdateDto> getUserById(Long id) {
        return userRepository.findById(id)
                .map(user -> UserUpdateDto.builder()
                        .email(user.getEmail())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .phoneNumber(user.getPhoneNumber())
                        .role(user.getRole())
                        .build());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserResponseDto> viewUserById(Long id) {
        return userRepository.findById(id)
                .map(this::mapToResponseDto);
    }


    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + id));

        user.setDeleted(true);
        userRepository.save(user);

        log.info("Soft-deleted user with ID: {}", id);
    }



    @Override
    public Optional<UserResponseDto> getUserByEmail(String email) {
        return userRepository.findByEmailAndIsDeletedFalse(email)
                .map(this::mapToResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findByIsDeletedFalse()
                .stream()
                .map(this::mapToResponseDto)
                .toList(); // or .collect(Collectors.toList())
    }



    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmailAndIsDeletedFalse(email);
    }

    // Mapper method
    private UserResponseDto mapToResponseDto(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
