package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.customer.CustomerDto;
import com.leangsim.tailorshop.dto.customer.CustomerCreateDto;
import com.leangsim.tailorshop.dto.customer.CustomerUpdateDto;
import com.leangsim.tailorshop.entity.Customer;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface CustomerMapper {

    CustomerDto toDto(Customer customer);

    Customer toEntity(CustomerCreateDto dto);

    @Mapping(target = "measurements", ignore = true)
    @Mapping(target = "tailoringOrders", ignore = true)
    @Mapping(target = "sales", ignore = true)
    void updateEntityFromDto(CustomerUpdateDto dto, @MappingTarget Customer customer);
}