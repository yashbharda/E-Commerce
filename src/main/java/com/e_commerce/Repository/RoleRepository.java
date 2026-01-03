package com.e_commerce.Repository;

import com.e_commerce.Entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role,Integer>
{
    boolean existsByRoleNameIgnoreCase(String roleName);

    Optional<Role> findByRoleNameIgnoreCase(String role);

    //Page<Role> findByRoleNameContainingIgnoreCase(String roleName, Pageable pageable);
}
