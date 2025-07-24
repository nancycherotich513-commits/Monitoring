package com.quicksight.auth.dto;


import com.quicksight.auth.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String accessToken;
    private String tokenType;
    private String expiresIn;
    private String userEmail;
    private Role userRole;
    private String userName;

}
