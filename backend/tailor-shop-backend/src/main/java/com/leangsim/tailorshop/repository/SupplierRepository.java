package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long>, JpaSpecificationExecutor<Supplier> {

    Optional<Supplier> findBySupplierCode(String supplierCode);

    Optional<Supplier> findByName(String name);

    Optional<Supplier> findByPhone(String phone);

    boolean existsBySupplierCode(String supplierCode);
}