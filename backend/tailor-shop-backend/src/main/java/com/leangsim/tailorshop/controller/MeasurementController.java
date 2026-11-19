package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.measurement.*;
import com.leangsim.tailorshop.service.MeasurementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/measurements")
@RequiredArgsConstructor
@Tag(name = "Measurement", description = "Customer measurement API")
public class MeasurementController {

    private final MeasurementService measurementService;

    @PostMapping
    public ResponseEntity<ApiResponse<MeasurementDto>> create(@RequestBody MeasurementCreateDto dto) {
        return ResponseEntity.ok(measurementService.createMeasurement(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MeasurementDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(measurementService.getMeasurementById(id));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<MeasurementDto>>> getByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(measurementService.getMeasurementsByCustomerId(customerId));
    }
}