package com.leangsim.tailorshop.controller;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.fabric.*;
import com.leangsim.tailorshop.service.FabricService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/fabrics")
@RequiredArgsConstructor
@Tag(name = "Fabric", description = "Fabric management API")
public class FabricController {

    private final FabricService fabricService;

    @PostMapping
    @Operation(summary = "Create fabric")
    public ResponseEntity<ApiResponse<FabricDto>> create(@RequestBody FabricCreateDto dto) {
        return ResponseEntity.ok(fabricService.createFabric(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FabricDto>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(fabricService.getFabricById(id));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<FabricDto>>> getAll(SearchCriteria criteria) {
        return ResponseEntity.ok(fabricService.getAllFabrics(criteria));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FabricDto>> update(@PathVariable Long id, @RequestBody FabricUpdateDto dto) {
        return ResponseEntity.ok(fabricService.updateFabric(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        return ResponseEntity.ok(fabricService.deleteFabric(id));
    }
}