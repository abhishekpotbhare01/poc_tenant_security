package com.caregrid.dto;

import com.caregrid.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
    private Long tenantId;
    private String hospitalName;
}
