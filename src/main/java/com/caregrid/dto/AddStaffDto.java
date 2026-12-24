package com.caregrid.dto;

import com.caregrid.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddStaffDto {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private Role role;

}