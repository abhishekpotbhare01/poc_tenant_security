package com.caregrid.entity;


import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tenants")
@Data
public class Tenant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String hospitalName;
    private String city;
    @Column(nullable = false)
    private SubscriptionPlan subscriptionPlan=SubscriptionPlan.STANDARD;
    @Column(nullable = false)
    private boolean active=true;


}
