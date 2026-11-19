package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.fabric.FabricDto;
import com.leangsim.tailorshop.dto.fabric.FabricCreateDto;
import com.leangsim.tailorshop.dto.fabric.FabricUpdateDto;
import com.leangsim.tailorshop.entity.Fabric;
import com.leangsim.tailorshop.entity.Supplier;
import com.leangsim.tailorshop.mapper.FabricMapper;
import com.leangsim.tailorshop.repository.FabricRepository;
import com.leangsim.tailorshop.repository.SupplierRepository;
import com.leangsim.tailorshop.service.FabricService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FabricServiceImpl implements FabricService {

    private final FabricRepository fabricRepository;
    private final SupplierRepository supplierRepository;
    private final FabricMapper fabricMapper;

    @Override
    @Transactional
    public ApiResponse<FabricDto> createFabric(FabricCreateDto dto) {
        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new RuntimeException("Supplier not found"));
        Fabric fabric = fabricMapper.toEntity(dto);
        fabric.setSupplier(supplier);
        Fabric savedFabric = fabricRepository.save(fabric);
        return ApiResponse.success("Fabric created successfully", fabricMapper.toDto(savedFabric));
    }

    @Override
    @Transactional
    public ApiResponse<FabricDto> updateFabric(Long id, FabricUpdateDto dto) {
        Fabric fabric = fabricRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fabric not found"));
        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new RuntimeException("Supplier not found"));
        fabricMapper.updateEntityFromDto(dto, fabric);
        fabric.setSupplier(supplier);
        Fabric savedFabric = fabricRepository.save(fabric);
        return ApiResponse.success("Fabric updated successfully", fabricMapper.toDto(savedFabric));
    }

    @Override
    @Transactional
    public ApiResponse<Void> deleteFabric(Long id) {
        if (!fabricRepository.existsById(id)) {
            throw new RuntimeException("Fabric not found");
        }
        fabricRepository.deleteById(id);
        return ApiResponse.success("Fabric deleted successfully", null);
    }

    @Override
    public ApiResponse<FabricDto> getFabricById(Long id) {
        Fabric fabric = fabricRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fabric not found"));
        return ApiResponse.success("Fabric retrieved successfully", fabricMapper.toDto(fabric));
    }

    @Override
    public ApiResponse<PageResponse<FabricDto>> getAllFabrics(SearchCriteria criteria) {
        Pageable pageable = criteria == null ? PageRequest.of(0, 20) : PageRequest.of(criteria.getPage() != null ? criteria.getPage() : 0, criteria.getSize() != null ? criteria.getSize() : 20);
        Page<Fabric> page = fabricRepository.findAll(pageable);
        PageResponse<FabricDto> response = new PageResponse<>(
                page.getContent().stream().map(fabricMapper::toDto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success("Fabrics retrieved successfully", response);
    }

    @Override
    public ApiResponse<PageResponse<FabricDto>> findBySupplier(Long supplierId, SearchCriteria criteria) {
        supplierRepository.findById(supplierId).orElseThrow(() -> new RuntimeException("Supplier not found"));
        List<Fabric> fabrics = fabricRepository.findBySupplierId(supplierId);
        PageResponse<FabricDto> response = new PageResponse<>(
                fabrics.stream().map(fabricMapper::toDto).toList(),
                0,
                fabrics.size(),
                fabrics.size(),
                fabrics.isEmpty() ? 0 : 1
        );
        return ApiResponse.success("Fabrics retrieved successfully", response);
    }

    @Override
    @Transactional
    public ApiResponse<Void> stockIn(Long fabricId, BigDecimal quantity, String note) {
        Fabric fabric = fabricRepository.findById(fabricId)
                .orElseThrow(() -> new RuntimeException("Fabric not found"));
        fabric.setAvailableMeter(fabric.getAvailableMeter().add(quantity));
        fabricRepository.save(fabric);
        return ApiResponse.success("Fabric stock increased successfully", null);
    }

    @Override
    @Transactional
    public ApiResponse<Void> stockOut(Long fabricId, BigDecimal quantity, String note) {
        Fabric fabric = fabricRepository.findById(fabricId)
                .orElseThrow(() -> new RuntimeException("Fabric not found"));
        if (fabric.getAvailableMeter().compareTo(quantity) < 0) {
            throw new RuntimeException("Insufficient fabric stock");
        }
        fabric.setAvailableMeter(fabric.getAvailableMeter().subtract(quantity));
        fabricRepository.save(fabric);
        return ApiResponse.success("Fabric stock decreased successfully", null);
    }
}