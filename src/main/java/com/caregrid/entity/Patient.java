package com.caregrid.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "patients")
@Getter
@Setter
@NoArgsConstructor
public class Patient extends TenantScopedEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fullName;
    private String phone;
    private String bloodGroup;
    @Enumerated(EnumType.STRING)
    private Gender gender;
    private LocalDateTime createdAt=LocalDateTime.now();

}


