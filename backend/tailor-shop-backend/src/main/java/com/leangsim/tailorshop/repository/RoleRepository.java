package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long>, JpaSpecificationExecutor<Role> {

    Optional<Role> findByRoleCode(String roleCode);

    Optional<Role> findByName(String name);

    boolean existsByRoleCode(String roleCode);
}