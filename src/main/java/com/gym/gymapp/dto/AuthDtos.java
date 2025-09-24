package com.gym.gymapp.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthDtos {

    public static class ChangePasswordReq {
        @NotBlank public String username;
        @NotBlank public String oldPassword;
        @NotBlank public String newPassword;
    }
}
