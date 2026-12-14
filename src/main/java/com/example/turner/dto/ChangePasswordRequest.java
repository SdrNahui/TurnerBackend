package com.example.turner.dto;

import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest (
        @NotBlank
        String currentPassword,
        String newUsername,
        String newPassword
    ){}