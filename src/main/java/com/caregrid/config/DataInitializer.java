package com.caregrid.config;

import com.caregrid.entity.Role;
import com.caregrid.entity.SubscriptionPlan;
import com.caregrid.entity.Tenant;
import com.caregrid.entity.User;
import com.caregrid.repository.TenantRepository;
import com.caregrid.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.super-admin.name}")
    private String superAdminName;

    @Value("${app.super-admin.email}")
    private String superAdminEmail;

    @Value("${app.super-admin.password}")
    private String superAdminPassword;

    public DataInitializer(TenantRepository tenantRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {

        String normalizedEmail= superAdminEmail.toLowerCase().trim();

        if(!userRepository.existsByEmail(superAdminEmail)){
            Tenant platformTenant=new Tenant();
            platformTenant.setHospitalName("CareGrid Platform HQ");
            platformTenant.setCity("Pune");
            platformTenant.setSubscriptionPlan(SubscriptionPlan.ENTERPRISE);
            platformTenant = tenantRepository.save(platformTenant);

            //create SUPER_ADMIN user

            User superAdmin=new User();
            superAdmin.setTenantId(platformTenant.getId());
            superAdmin.setFirstName(superAdminName);
            superAdmin.setEmail(normalizedEmail);
            superAdmin.setPasswordHash(passwordEncoder.encode(superAdminPassword));
            superAdmin.setRole(Role.SUPER_ADMIN);
            userRepository.save(superAdmin);

            System.out.println("Seeded SUPER_ADMIN -> Email: "+superAdminEmail+ "| Password: "+superAdminPassword);
        }

    }
}
