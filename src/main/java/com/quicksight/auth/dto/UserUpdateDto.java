package com.quicksight.auth.dto;

import com.quicksight.auth.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDto {

    @Email(message = "Email should be valid")
    private String email;
    
    private String firstName;
    private String lastName;
    
    @Pattern(regexp = "^[+]?[(]?[0-9]{1,4}[)]?[-\\s.]?[0-9]{1,10}[-\\s.]?[0-9]{1,10}$", 
             message = "Phone number format is invalid")
    private String phoneNumber;
    
    private Role role;

}