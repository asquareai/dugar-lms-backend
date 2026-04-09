package com.dugar.dugarlms20.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}