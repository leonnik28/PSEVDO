package com.db.bsuir.security.repository;

import com.db.bsuir.security.model.role.Role;
import com.db.bsuir.security.model.role.RoleEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleEnum roleName);

}
