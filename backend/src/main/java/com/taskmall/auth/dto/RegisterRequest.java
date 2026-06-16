package com.taskmall.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 4, max = 64) String account,
        @NotBlank @Size(min = 6, max = 64) String password,
        String inviteCode
) {
}