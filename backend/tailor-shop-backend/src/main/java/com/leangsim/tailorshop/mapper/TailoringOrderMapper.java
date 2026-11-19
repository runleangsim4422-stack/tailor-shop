package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.tailoring.*;
import com.leangsim.tailorshop.entity.TailoringOrder;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface TailoringOrderMapper {

    // The entity holds objects (customer, tailor, measurement) while the DTO holds
    // ids and names, so these must be mapped explicitly. Without them customerName,
    // customerId, tailorName, tailorId and measurementId always come back null.
    @Mapping(source = "customer.id", target = "customerId")
    @Mapping(source = "customer.name", target = "customerName")
    @Mapping(source = "tailor.id", target = "tailorId")
    @Mapping(source = "tailor.fullName", target = "tailorName")
    @Mapping(source = "measurement.id", target = "measurementId")
    TailoringOrderDto toDto(TailoringOrder order);

    TailoringOrder toEntity(TailoringOrderCreateDto dto);

    void updateEntityFromDto(TailoringOrderUpdateDto dto, @MappingTarget TailoringOrder order);
}