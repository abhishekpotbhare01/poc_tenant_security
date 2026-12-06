package com.caregrid.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterHospitalRequest {
    @NotBlank
    private String hospitalName;
    @NotBlank
    private String city;
    @NotBlank
    private String adminName;

    @Email
    @NotBlank
    private String adminEmail;
    @NotBlank
    private String password;
}
