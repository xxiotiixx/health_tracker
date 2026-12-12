package com.healthtracker.api;

import jakarta.validation.constraints.NotBlank;

public record CredentialsRequest(@NotBlank String username, @NotBlank String password) {
}