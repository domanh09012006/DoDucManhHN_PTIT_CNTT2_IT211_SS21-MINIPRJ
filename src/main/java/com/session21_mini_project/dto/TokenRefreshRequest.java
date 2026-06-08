package com.session21_mini_project.dto;

import lombok.Data;

@Data
public class TokenRefreshRequest {
    private String refreshToken;
}
