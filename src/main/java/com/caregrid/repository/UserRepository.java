package com.caregrid.repository;

import com.caregrid.entity.Role;
import com.caregrid.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findAllByTenantId(Long tenantId);
    List<User> findAllByTenantIdAndRole(Long tenantId, Role role);

    Optional<User> findByIdAndTenantIdAndRole(Long id,Long tenantId,Role role);
}
