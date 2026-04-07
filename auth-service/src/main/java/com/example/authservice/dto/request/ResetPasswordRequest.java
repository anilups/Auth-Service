package com.example.authservice.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ResetPasswordRequest {

    @Schema(example = "reset-token-12345")
    private String token;

    @Schema(example = "newpassword123")
    private String newPassword;
}
