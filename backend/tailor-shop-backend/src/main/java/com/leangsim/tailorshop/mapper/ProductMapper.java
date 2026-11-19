package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.product.ProductDto;
import com.leangsim.tailorshop.dto.product.ProductCreateDto;
import com.leangsim.tailorshop.dto.product.ProductUpdateDto;
import com.leangsim.tailorshop.dto.product.ProductLowStockDto;
import com.leangsim.tailorshop.entity.Product;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ProductMapper {

    ProductDto toDto(Product product);

    Product toEntity(ProductCreateDto dto);

    @Mapping(target = "saleItems", ignore = true)
    @Mapping(target = "purchaseItems", ignore = true)
    @Mapping(target = "inventoryTransactions", ignore = true)
    void updateEntityFromDto(ProductUpdateDto dto, @MappingTarget Product product);

    ProductLowStockDto toLowStockDto(Product product);
}