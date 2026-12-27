package com.caregrid.dto;

import com.caregrid.entity.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PatientRequest {

    @NotBlank(message = "First Name is required")
    private String firstName;
    @NotBlank(message = "Last Name is required")
    private String lastName;
    private String phone;
    private String bloodGroup;
    @NotNull(message = "Gender is required")
    private Gender gender;

    @Email(message = "Invalid email format")
    private String email;
    private String password;
}
