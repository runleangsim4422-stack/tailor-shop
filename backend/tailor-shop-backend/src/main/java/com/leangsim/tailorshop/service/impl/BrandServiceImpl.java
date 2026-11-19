package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.brand.BrandDto;
import com.leangsim.tailorshop.entity.Brand;
import com.leangsim.tailorshop.mapper.BrandMapper;
import com.leangsim.tailorshop.repository.BrandRepository;
import com.leangsim.tailorshop.service.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;
    private final BrandMapper brandMapper;

    @Override
    @Transactional
    public ApiResponse<BrandDto> createBrand(com.leangsim.tailorshop.dto.brand.BrandCreateDto dto) {
        if (brandRepository.findByName(dto.getName()).isPresent()) {
            throw new RuntimeException("Brand already exists");
        }
        Brand brand = new Brand();
        brand.setName(dto.getName());
        brand.setDescription(dto.getDescription());
        Brand savedBrand = brandRepository.save(brand);
        return ApiResponse.success("Brand created successfully", brandMapper.toDto(savedBrand));
    }

    @Override
    @Transactional
    public ApiResponse<BrandDto> updateBrand(Long id, com.leangsim.tailorshop.dto.brand.BrandUpdateDto dto) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Brand not found"));
        brand.setName(dto.getName());
        brand.setDescription(dto.getDescription());
        Brand savedBrand = brandRepository.save(brand);
        return ApiResponse.success("Brand updated successfully", brandMapper.toDto(savedBrand));
    }

    @Override
    @Transactional
    public ApiResponse<Void> deleteBrand(Long id) {
        if (!brandRepository.existsById(id)) {
            throw new RuntimeException("Brand not found");
        }
        brandRepository.deleteById(id);
        return ApiResponse.success("Brand deleted successfully", null);
    }

    @Override
    public ApiResponse<BrandDto> getBrandById(Long id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Brand not found"));
        return ApiResponse.success("Brand retrieved successfully", brandMapper.toDto(brand));
    }

    @Override
    public ApiResponse<PageResponse<BrandDto>> getAllBrands(SearchCriteria criteria) {
        Pageable pageable = criteria == null ? PageRequest.of(0, 20) : PageRequest.of(criteria.getPage() != null ? criteria.getPage() : 0, criteria.getSize() != null ? criteria.getSize() : 20);
        Page<Brand> page = brandRepository.findAll(pageable);
        PageResponse<BrandDto> response = new PageResponse<>(
                page.getContent().stream().map(brandMapper::toDto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success("Brands retrieved successfully", response);
    }
}