package com.dugar.dugarlms20.dto;

import lombok.Data;
import java.util.List;

@Data
public class AuthResponse {
    private String token; // New field
    private String username;
    private String fullName;
    private String roleName;
    private List<MenuResponseDTO> menuTree;
}