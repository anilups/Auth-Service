package com.example.authservice.dto.resp;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    @Schema(example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhbmlsQGdtYWlsLmNvbSIsImlhdCI6MTY4MDkxMjAwMCwiZXhwIjoxNjgwOTE1NjAwfQ.example")
    private String accessToken;

    @Schema(example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhbmlsQGdtYWlsLmNvbSIsImlhdCI6MTY4MDkxMjAwMCwiZXhwIjoxNjgwOTE1NjAwfQ.example")
    private String refreshToken;

    @Schema(example = "Bearer")
    private String tokenType;

    @Schema(example = "86400000")
    private Long expiresIn;

    @Schema(example = "user-123")
    private String userId;

    @Schema(example = "anil@gmail.com")
    private String email;

    @Schema(example = "Anil")
    private String firstName;

    @Schema(example = "Baral")
    private String lastName;

    @Schema(example = "[\"USER\"]")
    private Set<String> roles;
}