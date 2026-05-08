package com.app.bidwise.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String email;
    private String password;
}
