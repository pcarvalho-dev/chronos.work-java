package com.chronoswork.dto.response;

import com.chronoswork.models.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String message;
    private UserResponse user;
    private String accessToken;
    private String refreshToken;
}
