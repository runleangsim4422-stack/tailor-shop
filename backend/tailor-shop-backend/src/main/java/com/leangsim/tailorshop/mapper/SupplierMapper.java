package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.supplier.SupplierDto;
import com.leangsim.tailorshop.dto.supplier.SupplierCreateDto;
import com.leangsim.tailorshop.dto.supplier.SupplierUpdateDto;
import com.leangsim.tailorshop.entity.Supplier;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface SupplierMapper {

    SupplierDto toDto(Supplier supplier);

    Supplier toEntity(SupplierCreateDto dto);

    void updateEntityFromDto(SupplierUpdateDto dto, @MappingTarget Supplier supplier);
}