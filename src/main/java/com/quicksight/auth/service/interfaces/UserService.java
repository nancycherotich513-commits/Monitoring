package com.quicksight.auth.service.interfaces;

import com.quicksight.auth.dto.UserRegistrationDto;
import com.quicksight.auth.dto.UserResponseDto;
import com.quicksight.auth.dto.UserUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UserService {

    UserResponseDto createUser(UserRegistrationDto registrationDto);

    UserResponseDto updateUser(Long id, UserUpdateDto updateDto);

    void deleteUser(Long id);

    Optional<UserUpdateDto> getUserById(Long id);

    Optional<UserResponseDto> viewUserById(Long id);


    Optional<UserResponseDto> getUserByEmail(String email);

    List<UserResponseDto> getAllUsers();

    boolean existsByEmail(String email);
}
