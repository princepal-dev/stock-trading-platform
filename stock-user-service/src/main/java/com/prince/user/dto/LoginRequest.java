package com.prince.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    @Email(message = "invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank (message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;
}
