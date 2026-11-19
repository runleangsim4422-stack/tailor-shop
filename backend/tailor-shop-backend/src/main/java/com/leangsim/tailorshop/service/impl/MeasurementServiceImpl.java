package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.measurement.MeasurementDto;
import com.leangsim.tailorshop.dto.measurement.MeasurementCreateDto;
import com.leangsim.tailorshop.entity.Customer;
import com.leangsim.tailorshop.entity.Measurement;
import com.leangsim.tailorshop.mapper.MeasurementMapper;
import com.leangsim.tailorshop.repository.CustomerRepository;
import com.leangsim.tailorshop.repository.MeasurementRepository;
import com.leangsim.tailorshop.service.MeasurementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class MeasurementServiceImpl implements MeasurementService {

    private final MeasurementRepository measurementRepository;
    private final CustomerRepository customerRepository;
    private final MeasurementMapper measurementMapper;

    @Override
    @Transactional
    public ApiResponse<MeasurementDto> createMeasurement(MeasurementCreateDto dto) {
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Measurement measurement = measurementMapper.toEntity(dto);
        measurement.setCustomer(customer);
        Measurement savedMeasurement = measurementRepository.save(measurement);
        return ApiResponse.success("Measurement created successfully", measurementMapper.toDto(savedMeasurement));
    }

    @Override
    public ApiResponse<MeasurementDto> getMeasurementById(Long id) {
        Measurement measurement = measurementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Measurement not found"));
        return ApiResponse.success("Measurement retrieved successfully", measurementMapper.toDto(measurement));
    }

    @Override
    public ApiResponse<java.util.List<MeasurementDto>> getMeasurementsByCustomerId(Long customerId) {
        List<Measurement> measurements = measurementRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
        return ApiResponse.success("Measurements retrieved successfully",
                measurements.stream().map(measurementMapper::toDto).toList());
    }
}