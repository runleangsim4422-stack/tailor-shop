package com.leangsim.tailorshop.repository;

import com.leangsim.tailorshop.entity.Measurement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MeasurementRepository extends JpaRepository<Measurement, Long>, JpaSpecificationExecutor<Measurement> {

    java.util.List<Measurement> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}