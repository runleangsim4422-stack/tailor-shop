package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.brand.BrandDto;
import com.leangsim.tailorshop.entity.Brand;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface BrandMapper {

    BrandDto toDto(Brand brand);
}