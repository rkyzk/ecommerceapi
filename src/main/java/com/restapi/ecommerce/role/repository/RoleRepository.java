package com.restapi.ecommerce.role.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restapi.ecommerce.enums.AppRole;
import com.restapi.ecommerce.role.entity.Role;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
	Optional<Role> findByRoleName(AppRole role);
	Optional<Role> save(AppRole role);
}
