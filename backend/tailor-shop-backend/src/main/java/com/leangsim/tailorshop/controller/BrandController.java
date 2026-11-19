package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.brand.*;
import com.leangsim.tailorshop.service.BrandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/brands")
@RequiredArgsConstructor
@Tag(name = "Brand", description = "Brand management API")
public class BrandController {

    private final BrandService brandService;

    @PostMapping
    public ResponseEntity<ApiResponse<BrandDto>> create(@RequestBody BrandCreateDto dto) {
        return ResponseEntity.ok(brandService.createBrand(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BrandDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(brandService.getBrandById(id));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<BrandDto>>> getAll(SearchCriteria criteria) {
        return ResponseEntity.ok(brandService.getAllBrands(criteria));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BrandDto>> update(@PathVariable Long id, @RequestBody BrandUpdateDto dto) {
        return ResponseEntity.ok(brandService.updateBrand(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        return ResponseEntity.ok(brandService.deleteBrand(id));
    }
}