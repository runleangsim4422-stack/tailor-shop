package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.sale.SaleDto;
import com.leangsim.tailorshop.dto.sale.SaleItemDto;
import com.leangsim.tailorshop.entity.Sale;
import com.leangsim.tailorshop.entity.SaleItem;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface SaleMapper {

    SaleDto toDto(Sale sale);

    SaleItemDto toItemDto(SaleItem item);
}