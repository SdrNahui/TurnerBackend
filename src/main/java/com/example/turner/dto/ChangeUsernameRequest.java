package com.example.turner.dto;

import jakarta.validation.constraints.NotBlank;

public record ChangeUsernameRequest (
        @NotBlank
        String currentPassword,
        @NotBlank
        String newUsername
) {}
