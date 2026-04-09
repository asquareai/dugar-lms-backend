package com.dugar.dugarlms20.service;

import com.dugar.dugarlms20.config.JwtUtils; // Added this missing import
import com.dugar.dugarlms20.dto.*;
import com.dugar.dugarlms20.entity.*;
import com.dugar.dugarlms20.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RolePermissionRepository rolePermissionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    public AuthResponse login(LoginRequest request) {
        String newHash = passwordEncoder.encode("admin123");
        System.out.println("YOUR MACHINE HASH: " + newHash);

        // 1. Fetch User
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        System.out.println("Input Password: " + request.getPassword());
        System.out.println("DB Hashed Password: " + user.getPassword());
        System.out.println("Matches? " + passwordEncoder.matches(request.getPassword(), user.getPassword()));

        String testHash = "$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.TVuHOnu";
        boolean testMatches = passwordEncoder.matches("admin123", testHash);
        System.out.println("Hardcoded Match Test: " + testMatches);

        // 2. Validate Password (BCrypt)
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        // 3. Check Account Status
        if (user.getIsActive() == null || !user.getIsActive()) {
            throw new RuntimeException("Account is inactive");
        }

        // 4. Generate JWT Token
        String token = jwtUtils.generateToken(user.getUsername());

        // 5. Fetch Role-based Permissions
        List<RolePermission> permissions = rolePermissionRepository.findByRoleRoleId(user.getRole().getRoleId());

        // 6. Build Structured Response
        AuthResponse response = new AuthResponse();
        response.setToken(token);
        response.setUsername(user.getUsername());
        response.setFullName(user.getFullName());
        response.setRoleName(user.getRole().getRoleName());

        // 7. Generate Recursive Menu Hierarchy
        response.setMenuTree(buildMenuTree(permissions, null));

        return response;
    }

    private List<MenuResponseDTO> buildMenuTree(List<RolePermission> permissions, Long parentId) {
        return permissions.stream()
                .filter(p -> Objects.equals(p.getMenu().getParentId(), parentId))
                .map(p -> {
                    MenuResponseDTO dto = new MenuResponseDTO();
                    dto.setMenuId(p.getMenu().getMenuId());
                    dto.setMenuName(p.getMenu().getMenuName());
                    dto.setUrlPath(p.getMenu().getUrlPath());
                    dto.setIcon(p.getMenu().getIcon());

                    MenuResponseDTO.PermissionsDTO permDto = new MenuResponseDTO.PermissionsDTO();
                    permDto.setCanView(p.getCanView());
                    permDto.setCanAdd(p.getCanAdd());
                    permDto.setCanEdit(p.getCanEdit());
                    permDto.setCanDelete(p.getCanDelete());
                    dto.setPermissions(permDto);

                    // Recursively find children of this menu
                    dto.setSubMenus(buildMenuTree(permissions, p.getMenu().getMenuId()));
                    return dto;
                })
                .collect(Collectors.toList());
    }
}