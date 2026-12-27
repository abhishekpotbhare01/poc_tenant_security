package com.caregrid.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "patients")
@Getter
@Setter
@NoArgsConstructor
public class Patient extends TenantScopedEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "first_name")
    private String firstName;
    @Column(name = "last_name")
    private String lastName;
    private String phone;
    private String bloodGroup;
    @Enumerated(EnumType.STRING)
    private Gender gender;
    @Column(name = "user_id", unique = true)
    private Long userId;
    private LocalDateTime createdAt = LocalDateTime.now();

}