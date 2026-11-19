package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.Fabric;
import com.leangsim.tailorshop.enums.FabricStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FabricRepository extends JpaRepository<Fabric, Long>, JpaSpecificationExecutor<Fabric> {

    Optional<Fabric> findByFabricCode(String fabricCode);

    List<Fabric> findBySupplierId(Long supplierId);

    List<Fabric> findByStatusOrderByCreatedAtDesc(FabricStatus status);

    List<Fabric> findByMaterialOrderByName(String material);
}