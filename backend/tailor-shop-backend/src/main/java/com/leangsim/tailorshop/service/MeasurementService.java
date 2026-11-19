package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.measurement.MeasurementDto;
import com.leangsim.tailorshop.dto.measurement.MeasurementCreateDto;

import java.util.List;

public interface MeasurementService {
    ApiResponse<MeasurementDto> createMeasurement(MeasurementCreateDto dto);
    ApiResponse<MeasurementDto> getMeasurementById(Long id);
    ApiResponse<java.util.List<MeasurementDto>> getMeasurementsByCustomerId(Long customerId);
}